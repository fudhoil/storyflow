# Deploy Storyflow API to Railway

## Prerequisites

- [Railway account](https://railway.com) (Hobby plan ~$5/mo; $5 usage credit included)
- GitHub repo with this project pushed
- Railway CLI optional: `npm i -g @railway/cli`

## Option A — Deploy from GitHub (recommended)

1. **Push the repo to GitHub**
   ```bash
   cd /path/to/storyflow
   git add .
   git commit -m "Add Storyflow backend and Android app"
   git remote add origin https://github.com/YOUR_USER/storyflow.git
   git push -u origin main
   ```

2. **Create a Railway project**
   - Go to [railway.com/new](https://railway.com/new)
   - **Deploy from GitHub repo** → select `storyflow`

3. **Set the service root directory** (monorepo)
   - Open the service → **Settings** → **Source**
   - **Root Directory:** `backend`
   - Save (Railway redeploys)

4. **Networking**
   - **Settings** → **Networking** → **Generate Domain**
   - Copy the URL, e.g. `https://storyflow-api-production.up.railway.app`

5. **Verify**
   ```bash
   curl https://YOUR-RAILWAY-URL.up.railway.app/health
   curl "https://YOUR-RAILWAY-URL.up.railway.app/api/search/users?q=lilpudu"
   ```

6. **Point the Android app**
   - Open Storyflow → **Settings** → **API base URL**
   - Enter your Railway URL **without** a trailing slash, e.g. `https://storyflow-api-production.up.railway.app`
   - Tap **Save API URL**

## Option B — Deploy with Railway CLI

```bash
npm i -g @railway/cli
railway login

cd backend
railway init          # create/link project
railway up            # deploy current folder
railway domain        # generate public URL
```

When using the CLI from `backend/`, you do **not** need to set Root Directory in the dashboard.

## Environment variables

| Variable | Required | Default |
|----------|----------|---------|
| `PORT` | No | Railway sets this automatically |
| `NODE_ENV` | No | `production` (optional) |

No secrets are required for the current API.

## Health checks

`railway.toml` configures `GET /health`. Chapter scraping can be slow; if deploys fail health checks, increase `healthcheckTimeout` in `railway.toml`.

## Costs (typical)

A small Node API on Railway Hobby often stays within the **$5/month** included credit. Monitor usage under **Project → Usage**.

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Build can't find `package.json` | Set **Root Directory** to `backend` |
| App can't reach API | Use `https://` URL in Android Settings, not `http://10.0.2.2` |
| 502 on search/chapter | Wattpad may block or slow; retry; check Railway logs |
| Cold start slow | Railway keeps services running on Hobby (unlike Render free tier) |

## Local vs production

| Environment | API URL |
|-------------|---------|
| Android emulator (local backend) | `http://10.0.2.2:3847` |
| Physical phone (local backend) | `http://YOUR_LAN_IP:3847` |
| Railway production | `https://your-app.up.railway.app` |
