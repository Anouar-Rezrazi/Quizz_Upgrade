# Quizz Upgrade - Android Quiz Application

An Android quiz application powered by Groq AI that generates dynamic quiz questions on any topic.

## Features

- 🤖 AI-powered quiz generation using Groq API
- 🔐 Firebase authentication and real-time database
- 📊 Quiz history tracking and leaderboards
- 🎤 Voice input support for topic selection
- 📸 User profile pictures (stored as Base64 in Firestore)
- ⚡ Fast quiz generation using llama-3.1-8b-instant

## Prerequisites

- Android SDK (minimum API 29, target API 36)
- Android Studio
- Groq API key (free from https://console.groq.com/)

## Setup Instructions

### 1. Clone the repository
```bash
git clone <repository-url>
cd Quizz_Upgrade
```

### 2. Configure API Keys

#### Groq API Key
1. Get your free Groq API key from https://console.groq.com/
2. Copy `local.properties.example` to `local.properties`:
   ```bash
   cp local.properties.example local.properties
   ```
3. Edit `local.properties` and add your Groq API key:
   ```
   groq.api.key=YOUR_GROQ_API_KEY_HERE
   ```

#### Firebase Configuration
- Firebase credentials are read from `app/google-services.json`
- This file is **NOT committed** to Git for security
- Ask the project maintainer for the Firebase configuration file, OR
- Set up your own Firebase project at https://firebase.google.com/

### 3. Build and Run

```bash
./gradlew build
./gradlew installDebug
```

Or use Android Studio:
- File → Open → Select the project folder
- Click Run (Shift + F10)

## Project Structure

```
app/
├── src/main/java/com/example/quizupg/
│   ├── HomeActivity.java          # Main screen with topic input
│   ├── DynamicQuizActivity.java    # Quiz questions display
│   ├── activity_score.java          # Quiz results screen
│   ├── HistoryActivity.java         # Quiz history list
│   ├── GroqQuizService.java         # Groq API integration
│   └── QuizResult.java              # Quiz history data model
└── res/                             # Layout and resource files
```

## Security Note

⚠️ **Never commit the following files:**
- `local.properties` (contains API keys)
- `app/google-services.json` (Firebase credentials)

These are properly gitignored. To verify before pushing to GitHub:
```bash
git status  # Should NOT show local.properties or google-services.json
```

## Technologies Used

- **Language:** Java
- **Build System:** Gradle with Kotlin DSL
- **API:** Groq API (OpenAI-compatible)
- **Backend:** Firebase (Authentication, Firestore)
- **HTTP Client:** OkHttp3
- **JSON:** Gson

## Dependencies

See `app/build.gradle.kts` for the complete list.

Key dependencies:
- Firebase: 34.11.0
- OkHttp3: 4.12.0
- Gson: 2.10.1

## API Integration

The app uses **Groq API** with the following configuration:
- **Model:** llama-3.1-8b-instant (fast, cost-effective)
- **Endpoint:** https://api.groq.com/openai/v1/chat/completions
- **Rate Limit:** 250K tokens/minute (free tier)
- **Cost:** ~$0.05-0.08 per 1M tokens (negligible for quiz generation)

## Contributing

1. Create a feature branch
2. Make your changes
3. Ensure all API keys are removed before committing
4. Push and create a pull request

## License

Specify your license here

## Support

For issues or questions, please create an GitHub issue or contact the maintainers.
