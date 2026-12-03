# DEPLOY-K8S.md — Deploy `lab-raj-fullstack` to K3s (192.168.20.113) using Rancher (192.168.20.112)

The image `ghcr.io/isk6708/lab-raj-fullstack` is built by `.github/workflows/mydeployment.yml`.
This guide runs that image on the K3s cluster, importing every YAML from the **Rancher UI**.
No `kubectl` is needed on your PC.

---

## 0. The big picture

```
Browser ──► NodePort :30117 ──────────────┐
        └─► Traefik Ingress :80 (sslip.io) ┴─► Service ─► Pod (lab-raj, port 8117)
                                                             │
                                                             └─► PVC /app/data (SQLite)
                                                                  local-path  OR  Longhorn
```

| File | What it creates | Import? |
|---|---|---|
| `00-namespace-secret.yaml` | Namespace `lab-raj` + Secret `JWT_SECRET` | Always |
| `storage/pvc-local-path.yaml` | 1Gi volume on the node's disk | **Option A** (pick one) |
| `storage/pvc-longhorn.yaml` | 1Gi replicated Longhorn volume | **Option B** (pick one) |
| `01-deployment.yaml` | The app (1 replica) | Always |
| `access/service-nodeport.yaml` | `http://192.168.20.113:30117` | **Option 1** |
| `access/service-ingress.yaml` | `http://lab-raj.192.168.20.113.sslip.io` | **Option 2** (or both) |

**Import order:** namespace/secret → storage → deployment → access.

### Why only 1 replica?
The app uses **SQLite**, which is a single file with a single writer. Two pods writing to the same
file would corrupt it. So we use `replicas: 1`, `strategy: Recreate` and a `ReadWriteOnce` volume.
(Student exercise: move to PostgreSQL, and then you can scale out.)

---

## 1. Before you start

1. Build the image: GitHub → **Actions** → *Build & publish lab fullstack image (GHCR)* → **Run workflow**
   on branch `main` or `nov-2026`. These are the only branches that get the `:latest` tag.
2. Check that the package is **Public** (GitHub → Packages → `lab-raj-fullstack`).
3. Rancher → **☰ → Cluster Management**: the K3s cluster (192.168.20.113) shows **Active**.

### 1.1 CPU architecture: amd64 (default) or arm64

When you click **Run workflow**, choose **platform**:

| Choice | Builds | Tags pushed | Use when |
|---|---|---|---|
| `amd64` *(default)* | `linux/amd64` | `latest`, `sha-xxx`, `1.0.0` **+** `latest-amd64`, `sha-xxx-amd64`, `1.0.0-amd64` | All nodes are Intel/AMD (most VMs, PCs) |
| `arm64` | `linux/arm64` | `latest-arm64`, `sha-xxx-arm64`, `1.0.0-arm64` | ARM nodes: Raspberry Pi 4/5, Apple Silicon VMs, AWS Graviton, Oracle Ampere |
| `both` | `linux/amd64` + `linux/arm64` | `latest`, `sha-xxx`, `1.0.0` (multi-arch) **+** every tag again as `-amd64` and `-arm64` | Mixed cluster, or you want one image for every student |

So after a `both` build, the GHCR package has:

| Tag | Contains | Pull on |
|---|---|---|
| `latest` | amd64 **and** arm64 | any machine (Docker/Kubernetes picks the right one) |
| `latest-amd64` | amd64 only | Intel/AMD |
| `latest-arm64` | arm64 only | ARM |

Each image also carries a label with its own CPU:
```bash
docker inspect --format '{{ index .Config.Labels "io.heitech.image.arch" }}' ghcr.io/isk6708/lab-raj-fullstack:latest-arm64
# → arm64
```

Check your nodes: Rancher → *Cluster → Nodes* → column/label **`kubernetes.io/arch`**
(or `kubectl get nodes -L kubernetes.io/arch`).

- `both` is the safest choice for teaching. Kubernetes (and `docker pull`) automatically picks
  the variant that matches each node's CPU.
- ⚠ Building `amd64` again **replaces** `latest` with an amd64-only image, so arm64 nodes using
  `latest` stop working. Use `both` if anyone uses arm64.
- To pin a CPU, set the image in `01-deployment.yaml` to `:latest-amd64` or `:latest-arm64`.
  An `arm64`-only build has **no** plain `:latest`, so use `:latest-arm64`.
- For a single-architecture image on a mixed cluster, uncomment the `nodeSelector`
  (`kubernetes.io/arch`) in `01-deployment.yaml` so the pod lands on a matching node.
- Why the arm64 build is still fast: the Dockerfile builds Angular and Maven with
  `--platform=$BUILDPLATFORM` (natively on the amd64 runner, because the output is CPU-independent). Only the
  small runtime stage runs under QEMU emulation.

Building locally on your PC (Docker Desktop):
```bash
docker buildx build --platform linux/amd64 -t lab-raj:amd64 --load .
docker buildx build --platform linux/arm64 -t lab-raj:arm64 --load .
docker buildx imagetools inspect ghcr.io/isk6708/lab-raj-fullstack:latest   # shows Platform: lines
```

---

## 2. Step 1 — Namespace + Secret

1. Open `00-namespace-secret.yaml` and replace the `JWT_SECRET` value with your own random
   string of **at least 32 characters**. Do **not** commit the real value to GitHub.
   - Example generator (Git Bash / Linux): `openssl rand -base64 48`
2. Rancher → open the K3s cluster (**Cluster Explorer**) → click the **Import YAML** icon (⬆, top right).
3. Click **Read from File**, select `00-namespace-secret.yaml` (or paste it), then click **Import**.

> **Alternative without editing the file:** Rancher → *Storage → Secrets → Create → Opaque*,
> namespace `lab-raj`, name `lab-raj-secret`, key `JWT_SECRET`. In this case, import only the
> Namespace part of the file.

> **Tip:** new namespaces appear under *Not in a Project*. Use **Cluster → Projects/Namespaces → ⋮ → Move**
> to put `lab-raj` into a project (e.g. *Default*) for student RBAC.

---

## 3. Step 2 — Choose storage

| | **A. local-path** | **B. Longhorn** | NFS (for reference) |
|---|---|---|---|
| Install | None (built into K3s) | Helm chart from Rancher Apps | NFS server + `csi-driver-nfs` |
| Where data lives | Folder on **one** node | Replicated block volume across nodes | NFS share |
| Pod can move nodes? | ❌ pinned to that node | ✅ | ✅ |
| Snapshots / backups | ❌ | ✅ UI, S3/NFS backup target | depends on the server |
| Good for SQLite? | ✅ | ✅ (block device) | ⚠ file locking over NFS can corrupt SQLite |
| Best for | single node, quick demo | teaching real cluster storage | shared files (RWX), not databases |

Recommendation: start students on **A**, then do **B** as the "real cluster storage" lab.
Avoid NFS for this app because it uses SQLite.

### 3A. local-path (no install)

Check: Rancher → *Storage → StorageClasses* → `local-path` (default) exists.
Then **Import YAML** → `storage/pvc-local-path.yaml`.

The PVC stays **Pending** until the pod starts. This is normal: `WaitForFirstConsumer` waits for a
pod before choosing the node.

Data location on the node: `/var/lib/rancher/k3s/storage/pvc-…_lab-raj_lab-raj-data/heitechdata.db`

### 3B. Longhorn

#### 3B.1 Node prerequisites (run on **every** K3s node via SSH)

Ubuntu/Debian:
```bash
sudo apt update
sudo apt install -y open-iscsi nfs-common
sudo systemctl enable --now iscsid
```
RHEL/Rocky/Alma: `sudo dnf install -y iscsi-initiator-utils nfs-utils && sudo systemctl enable --now iscsid`

Check: `systemctl status iscsid` shows **active**.

Longhorn stores data in `/var/lib/longhorn` on each node. Give that disk some free space (≥10 GB is
comfortable for a lab).

#### 3B.2 Install from Rancher

1. Rancher → K3s cluster → **Apps → Charts** → search **Longhorn** → **Install**.
2. Namespace: `longhorn-system` (default). Click **Next**.
3. Settings to check (the *Edit Options* / *Edit YAML* tab):

   | Setting | Single-node K3s | 3+ nodes |
   |---|---|---|
   | `persistence.defaultClassReplicaCount` (StorageClass replicas) | **1** | 3 |
   | `defaultSettings.defaultReplicaCount` | **1** | 3 |
   | `persistence.defaultClass` (make Longhorn the default SC) | `false` (keep local-path default) | your choice |

   With 3 replicas on a single node, volumes still work but show **Degraded** because there is
   nowhere to place the other two copies.
4. Click **Install** and wait until all pods in `longhorn-system` are **Running** (2–5 min).
5. A **Longhorn** menu item appears in the cluster's left menu. This is the Longhorn UI.

#### 3B.3 Create the volume

**Import YAML** → `storage/pvc-longhorn.yaml`. In the Longhorn UI you will see the volume
`pvc-…` (*Detached* until the pod starts, then *Healthy*).

Student exercises with Longhorn:
- Take a **snapshot**, delete a todo, then revert the snapshot.
- Set a **backup target** (S3/NFS) and back up the volume.
- On a 3-node cluster: drain the node running the pod and watch it move with its data.

---

## 4. Step 3 — Deploy the app

**Import YAML** → `01-deployment.yaml`.

Watch: Rancher → *Workloads → Deployments → lab-raj*. The first start pulls the image and boots Java
(~30–90 s). The pod is **Ready** when `GET /index.html` returns 200.

Logs: *Workloads → Pods → lab-raj-… → ⋮ → View Logs*.

---

## 5. Step 4 — Expose the app

### Option 1 — NodePort

**Import YAML** → `access/service-nodeport.yaml`, then open **http://192.168.20.113:30117**

- Works with any node IP of the cluster.
- If it doesn't open, check that port `30117/tcp` is allowed by the node's firewall (`ufw` / `firewalld`).

### Option 2 — Ingress (Traefik, built into K3s)

**Import YAML** → `access/service-ingress.yaml`, then open **http://lab-raj.192.168.20.113.sslip.io**

- `sslip.io` is a public wildcard DNS: `anything.192.168.20.113.sslip.io` resolves to `192.168.20.113`.
  No DNS setup is needed, but the PC must be able to reach internet DNS.
- No internet? Change the `host:` to `lab-raj.local` and add this line to
  `C:\Windows\System32\drivers\etc\hosts` (as Administrator): `192.168.20.113  lab-raj.local`
- Check Traefik: Rancher → *Service Discovery → Services* (namespace `kube-system`) → `traefik`
  should be a **LoadBalancer** on ports 80/443.
- HTTPS (exercise): add a `tls:` block with a secret, or install **cert-manager** from Rancher Apps.

You can import both options at the same time because they use different Service names.

### Check

1. Open the URL → **Register** → **Login** → add a todo.
2. Delete the pod (*Pods → ⋮ → Delete*). Kubernetes creates a new one. Log in again: your todo is
   still there because the database is on the volume.
3. Refreshing the browser on `/todos` must **not** give 403 or 404. If it does, apply steps 2.1 and 2.2
   of `githubActionsDeployGuide.md` (security rules + `SpaController`).

---

## 6. Updating to a new image

1. Run the GitHub workflow again, choosing the same **platform** as before (see 1.1).
2. Rancher → *Deployments → lab-raj → ⋮ → Redeploy*. Because of `imagePullPolicy: Always`,
   this pulls the new `:latest`.
3. Better practice: use the `sha-xxxxxxx` tag from the Actions summary.
   *⋮ → Edit Config → Image* → `ghcr.io/isk6708/lab-raj-fullstack:sha-xxxxxxx`.
   You can then roll back with *⋮ → Rollback*.

With `Recreate` there are a few seconds of downtime during an update. This is expected with SQLite.

---

## 7. Troubleshooting

| Symptom | Likely cause → fix |
|---|---|
| `exec format error` in pod logs | Image CPU ≠ node CPU. Rebuild with platform `both`, or use `:latest-arm64` + `nodeSelector` |
| `no matching manifest for linux/arm64` | The tag has no arm64 variant. Rebuild with `arm64` or `both` |
| `ImagePullBackOff` | Package still private, or the tag doesn't exist (`:latest` is only built on `main`/`nov-2026`) |
| PVC `Pending` (local-path) | Normal until the pod is scheduled |
| PVC `Pending` (Longhorn) | Longhorn not installed/ready, or `iscsid` not running on the nodes |
| Pod `CrashLoopBackOff` | View Logs. Often `JWT_SECRET` is too short, or the secret name is wrong |
| `SQLITE_CANTOPEN` / permission denied | The volume is not writable by uid 1001. Check that `fsGroup: 1001` is in the deployment |
| Ingress gives 404 | Wrong host in the browser vs `host:` in the Ingress, or `ingressClassName` is not `traefik` |
| Pod stuck `ContainerCreating` (Longhorn, after node failure) | The volume is still attached to the old node. Wait ~1 min or detach it in the Longhorn UI |

---

## 8. Remove everything

Rancher → *Projects/Namespaces* → `lab-raj` → **Delete**. This removes the app, services, secret
**and the PVC/data**.
Longhorn: *Apps → Installed Apps → longhorn → Delete*. First set the setting
`deleting-confirmation-flag` to `true` in the Longhorn UI → *Settings*.
