# Wearly GitHub Pages Legal & Data Safety Docs

This directory contains static HTML pages ready to host on **GitHub Pages** for Google Play Console compliance (`com.wearly.vxrplm`):

- `index.html` — Legal & Data Deletion Center overview
- `privacy-policy.html` — Privacy Policy URL
- `terms.html` — Terms & Conditions URL
- `delete-account.html` — Google Play Account Deletion URL
- `delete-data.html` — Google Play Data Deletion URL

## Enabling GitHub Pages

1. Push this repository to GitHub (e.g., `https://github.com/<your-username>/<your-repo>`).
2. In your GitHub repository, open **Settings -> Pages**.
3. Under **Build and deployment**, set **Source** to **Deploy from a branch**.
4. Select your default branch (`main`) and folder **`/docs`**, then click **Save**.
5. Wait ~1 minute for GitHub Pages to publish your site at:
   `https://<your-username>.github.io/<your-repo>/`

## Updating the URLs Inside Wearly

1. Open **Wearly -> Profile & Settings -> GitHub Legal & Data Safety URLs**.
2. Tap **Edit GitHub URL**, enter your GitHub username and repository name (or full base URL), and save.
3. Alternatively, update `default_github_base_url` in `app/src/main/res/values/strings.xml` before publishing your Android App Bundle.
