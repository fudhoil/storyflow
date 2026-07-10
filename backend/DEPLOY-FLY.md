# Deploy Storyflow API to Fly.io

Singapore region (`sin`) is the default — low latency from Indonesia/Southeast Asia.

## Prerequisites

- [Fly.io account](https://fly.io/app/sign-up)
- Fly CLI: `brew install flyctl` or `curl -L https://fly.io/install.sh | sh`

## First-time deploy

```bash
cd backend

# Log in (opens browser)
fly auth login

# Create app + deploy (if fly.toml app name is taken, edit app = '...' in fly.toml)
fly launch --no-deploy --copy-config --name storyflow-api --region sin

# Deploy
fly deploy

# Open public URL
fly open /health
```

If `storyflow-api` is already taken globally, pick a unique name:

```bash
fly launch --no-deploy --copy-config --name storyflow-api-fudhoil --region sin
```

Then update `app = 'storyflow-api-fudhoil'` in `fly.toml`.

## Deploy updates

```bash
cd backend
fly deploy
```

## Verify

```bash
fly status
fly logs

curl https://YOUR-APP.fly.dev/health
curl "https://YOUR-APP.fly.dev/api/search/users?q=lilpudu"
```

Your public URL is: `https://<app-name>.fly.dev`

## Android app

Storyflow → **Settings** → **API base URL** → `https://storyflow-api.fly.dev` (your actual app name)

## Environment variables

```bash
fly secrets set NODE_ENV=production
```

`PORT` is set automatically by Fly (8080). No other secrets required.

## Costs (typical hobby API)

Fly.io is pay-as-you-go:

| Item | Approx. |
|------|---------|
| Shared 512MB VM (always on) | ~$3–5/mo |
| IPv4 address | ~$2/mo (optional; `.fly.dev` works without extra IPv4) |
| Scale to zero (`min_machines_running = 0`) | Cheaper when idle; cold start ~5–15s |

To scale to zero when idle (save money, slower first request):

```toml
# fly.toml — already configured:
min_machines_running = 0
auto_stop_machines = 'stop'
auto_start_machines = true
```

To keep always warm (better for mobile app UX):

```bash
fly scale count 1
# and set in fly.toml: min_machines_running = 1
```

## Monorepo note

Deploy **from the `backend/` folder**, not the repo root. The Dockerfile only copies `package.json` and `src/`.

## Troubleshooting

| Issue | Fix |
|-------|-----|
| `app name taken` | Change `app` in `fly.toml` to a unique name |
| Health check fails | `fly logs` — chapter routes are slow; `/health` should still pass |
| 502 on search/chapter | Wattpad rate limits; retry |
| Android can't connect | Use `https://` not `http://`; no trailing slash |

## GitHub auto-deploy (optional)

Connect repo in [Fly dashboard](https://fly.io/dashboard) → your app → **Deployments** → link GitHub, set **Root Directory** to `backend`.
