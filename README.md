<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/20e4505e-275c-43a5-a654-7ca1dbe12215

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device


## Web app version

You can now run a browser-based version of DeepVoyage:

1. From the repository root, run `python3 -m http.server 8080`
2. Open `http://localhost:8080` in your browser

This web version includes:
- City search input
- Live status/scan simulation
- Travel highlights and itinerary cards

## Deploy on Netlify

Yes — the static web app can be deployed directly on Netlify.

### Option 1: Deploy from Git (recommended)
1. Push this repository to GitHub/GitLab/Bitbucket.
2. In Netlify, choose **Add new site** → **Import an existing project**.
3. Select your repo and use these settings:
   - **Build command:** *(leave empty)*
   - **Publish directory:** `.`
4. Deploy site.

### Option 2: Manual drag-and-drop deploy
1. Zip the repository contents (or just `index.html`, `styles.css`, `app.js`, and `netlify.toml`).
2. In Netlify, open **Sites** and drag the zip/folder into the deploy area.

A `netlify.toml` file is included so Netlify automatically serves from the repository root with basic security headers.
