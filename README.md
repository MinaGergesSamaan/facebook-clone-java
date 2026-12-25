# Facebook Clone (Java)

A small social network written in Java for the Programming II course (Fall 2024) at Ain Shams University, Faculty of Computer and Information Sciences. It has two versions: a console app and a desktop app built with Swing.

## Features

- Register and log in, with a password strength check
- Profiles and user search
- Create and edit posts, react, comment and reply
- Friend requests and a friends list
- Messaging
- Notifications, liked posts and birthdays

## My part

This was a team project. My parts were the `User` and `Notifications` classes, in both the console and the GUI versions:

- **`User`**: registration and login, input validation (email, mobile, password strength), profiles, friends and pending requests, birthdays, and liked posts. It also saves the user's data at registration and after the profile, pending requests and birthday screens, through the shared `save` class.
- **`Notifications`**: alerts for friend requests and suggestions, messages, comments, replies, reactions, tags and birthdays.

## Project layout

```
console/src/facebook/   console version
gui/src/facebook/       Swing version (screens and components in gui/)
```

## Run it

You need a JDK (tested with JDK 21). Run these from the repository root.

Console version:

```bash
cd console
javac -d out src/facebook/*.java
java -cp out facebook.facebook
```

GUI version (macOS, Linux or Git Bash):

```bash
cd gui
javac -d out $(find src -name "*.java")
java -cp out facebook.facebook
```

GUI version (Windows PowerShell):

```powershell
cd gui
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out facebook.facebook
```

The app saves its data in a `Database/` folder created where you run it.

## Known limitations

This is a course project, not a secure application:

- Passwords are stored as plain text.
- Data is saved with Java serialization in local files, with no real database.
- There are no automated tests.
