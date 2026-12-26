# Wearly GitHub Pages Legal & Data Safety Docs

This directory contains static HTML pages ready to host on **GitHub Pages** for Google Play Console compliance (`com.wearly.vxrplm`):

- `index.html` — Legal & Data Deletion Center overview
- `privacy-policy.html` — Google Play Privacy Policy URL
- `delete-account.html` — Google Play Account Deletion URL
- `delete-data.html` — Google Play Data Deletion URL
- `terms.html` — Terms & Conditions URL
- `404.html` — GitHub Pages fallback navigation page

## How to Publish & Use in Google Play Console

1. Push this project to a **public** GitHub repository: `https://github.com/<your-username>/<your-repo>`.
2. Open your repository on GitHub and go to **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**.
4. Select your default branch (`main`) and set the folder to **`/docs`** (or `/ (root)` — identical files are in both), then click **Save**.
5. Wait 1–2 minutes for GitHub Pages to finish deploying, then verify each URL opens cleanly in an incognito browser before pasting into Google Play Console:
   - **Privacy Policy URL:** `https://<your-username>.github.io/<your-repo>/privacy-policy.html`
   - **Delete Account URL:** `https://<your-username>.github.io/<your-repo>/delete-account.html`
   - **Delete Data URL:** `https://<your-username>.github.io/<your-repo>/delete-data.html`
   - Do **not** paste `https://github.com/.../blob/...` — Play Console requires live rendered `.github.io` HTTPS URLs.
