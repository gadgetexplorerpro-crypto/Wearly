# Wearly — Digital Wardrobe & Outfit Planner (`com.wearly.vxrplm`)

Official legal and Google Play Console Data Safety pages are included in both the repository root (`/`) and `/docs/` so GitHub Pages serves them reliably whether you deploy from `/ (root)` or `/docs`.

## Included Pages
- [Privacy Policy](./privacy-policy.html) (`privacy-policy.html`)
- [Delete Account](./delete-account.html) (`delete-account.html`)
- [Delete Data](./delete-data.html) (`delete-data.html`)
- [Terms & Conditions](./terms.html) (`terms.html`)
- [Legal Center Overview](./index.html) (`index.html`)

## Google Play Console GitHub Pages Setup (Avoid 404 Errors)
1. Push this project to a **public** GitHub repository (`https://github.com/<YOUR_USERNAME>/<YOUR_REPO>`).
2. In GitHub, open **Settings → Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select **`main`**, choose **`/ (root)`** or **`/docs`**, and click **Save**.
4. Wait 1–2 minutes for GitHub Pages to publish. Paste these exact `.github.io` URLs (never `github.com/.../blob/...`) into Google Play Console:
   - **Privacy Policy URL:** `https://<YOUR_USERNAME>.github.io/<YOUR_REPO>/privacy-policy.html`
   - **Delete Account URL:** `https://<YOUR_USERNAME>.github.io/<YOUR_REPO>/delete-account.html`
   - **Delete Data URL:** `https://<YOUR_USERNAME>.github.io/<YOUR_REPO>/delete-data.html`
   *(If your repository is named `<YOUR_USERNAME>.github.io`, omit `/<YOUR_REPO>` from each URL.)*
