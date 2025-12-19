🩺 Glucoma – AI-Based Glaucoma Risk Screening App (Android)

Glucoma is a professional Android application designed to provide AI-based glaucoma risk screening and awareness using retinal fundus images.
The app securely authenticates users, allows image upload (camera/gallery), sends images to a backend ML API, and displays prediction results with confidence scores and history tracking.

⚠️ Medical Disclaimer:
This application is intended only for screening and awareness purposes.
It does NOT provide medical diagnosis or treatment recommendations.

📱 Features
🔐 Authentication

Secure Signup & Login

JWT-based authentication

Persistent session handling

Mandatory Delete Account option (Play Store compliant)

🖼 Retina Image Handling

Upload retinal image via:

📷 Camera

🖼 Gallery

Image preview before analysis

Safe image processing & memory handling

🤖 AI Prediction

Sends image to backend ML model

Receives:

Prediction (NORMAL / GLAUCOMA)

Confidence Score

Clean, color-coded result UI

📜 Screening History

View past predictions

Each record includes:

Retina image (Base64 decoded)

Prediction label

Confidence percentage

Date & time

Secure, user-specific history (JWT protected)

👤 User Menu

Profile

Screening History

Privacy Policy

Logout

Delete Account

🧠 Tech Stack
📱 Android App

Language: Java

UI: Material Design, ConstraintLayout

Architecture: Clean Activity-based structure

Networking: Retrofit + OkHttp

Image Handling: Bitmap, Base64 decoding

Session Management: SharedPreferences (JWT)

🌐 Backend (API)

Framework: Flask (Python)

ML Model: CNN (InceptionV3 based)

Authentication: JWT

Database: MongoDB

Image Handling: Base64 encoded images

🏗 Project Structure
app/
 ├── activities/
 │   ├── LoginActivity.java
 │   ├── SignUp.java
 │   ├── HomeActivity.java
 │   ├── ResultActivity.java
 │   ├── HistoryActivity.java
 │   ├── ProfileActivity.java
 │   └── PrivacyPolicyActivity.java
 │
 ├── network/
 │   ├── ApiClient.java
 │   ├── AuthApi.java
 │   ├── PredictionApi.java
 │   └── model/
 │       ├── LoginRequest.java
 │       ├── SignUpRequest.java
 │       ├── AuthResponse.java
 │       ├── PredictionResponse.java
 │       └── HistoryResponse.java
 │
 ├── adapters/
 │   └── HistoryAdapter.java
 │
 ├── utils/
 │   ├── FileUtils.java
 │   └── SessionManager.java
 │
 └── res/
     ├── layout/
     ├── drawable/
     ├── menu/
     └── values/

🔐 Authentication Flow

User signs up (no token returned)

User logs in

Backend returns JWT

JWT is securely stored

JWT is attached to:

Prediction requests

History fetch

Delete account request

📡 API Endpoints
🔑 Auth
POST   /auth/signup
POST   /auth/login
DELETE /user/delete

🤖 Prediction
POST /predict

📜 History
GET /history

📦 Sample History API Response
[
  {
    "prediction": "GLAUCOMA",
    "confidence": "82.11%",
    "timestamp": {
      "$date": "2025-12-17T15:41:55.827Z"
    },
    "image_base64": "/9j/4AAQSkZJRgABAQAAAQABAAD..."
  }
]

🧩 Error Handling

Clear separation between:

❌ Invalid credentials

🌐 Network failure

🔥 Server error

User-friendly messages

Token expiry handled safely

🛡 Play Store Compliance

✅ Privacy Policy screen
✅ Delete Account feature
✅ No hidden data collection
✅ Clear medical disclaimer
✅ Secure authentication
✅ No hard-coded credentials

🚀 Future Enhancements

Camera image cropping

Risk-level visualization chart

Offline history cache (Room DB)

Push notifications for reminders

Multi-language support

🧑‍💻 Author

Shoyeb Chaudhari
Android & AI Application Developer
