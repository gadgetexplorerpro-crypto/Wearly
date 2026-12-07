# Wearly GitHub Pages Legal & Data Safety Docs

This directory contains static HTML pages ready to host on **GitHub Pages** for Google Play Console compliance (`com.wearly.vxrplm`):

- `index.html` — Legal & Data Deletion Center overview
- `privacy-policy.html` — Privacy Policy URL
- `terms.html` — Terms & Conditions URL
- `delete-account.html` — Google Play Account Deletion URL
- `delete-data.html` — Google Play Data Deletion URL
- `404.html` — GitHub Pages fallback navigation page

## How to Fix a 404 Error on GitHub Pages

1. Push the project (including this `/docs` folder) to your GitHub repository: `https://github.com/<your-username>/<your-repo>`.
2. Open your repository on GitHub and go to **Settings -> Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**.
4. Select your default branch (e.g. `main`) and set the folder to **`/docs`** (do NOT leave it as `/ (root)`), then click **Save**.
5. Wait 1–2 minutes for GitHub Actions to publish your site. Your live base URL will be:
   - `https://<your-username>.github.io/<your-repo>` (or `https://<your-username>.github.io` if your repo is `<your-username>.github.io`).
   - Do **not** use `https://github.com/<your-username>/<your-repo>` directly—GitHub Pages URLs always use `.github.io`.

## Updating the URLs Inside Wearly

1. Open **Wearly -> Profile & Settings -> Privacy, Terms & Deletion URLs**.
2. Tap **Edit GitHub URL**, enter your GitHub username and repository name (or paste your URL), and save.
3. Tap **Test Live URLs** to confirm every link returns **Live (200 OK)**.
4. Optionally update `default_github_base_url` in `app/src/main/res/values/strings.xml` to your published `github.io` URL before building your release `.aab`.
