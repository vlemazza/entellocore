# EntelloCore

[![Java 25](https://img.shields.io/badge/Java-25-orange)](https://openjdk.org/)
[![Maven](https://img.shields.io/badge/build-Maven-C71A36)](https://maven.apache.org/)
[![Entelloverse](https://img.shields.io/badge/Entelloverse-10)]()
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

EntelloCore is a shared Java library for extracting social media posts and their associated media from URLs found in text messages.

It centralizes URL detection, platform-specific extraction, URL normalization and media collection, providing an extraction interface for applications in the EntelloVerse ecosystem.

## EntelloVerse ecosystem

EntelloCore is currently used by:

- [Entellord](https://github.com/vlemazza/entellord) - A Discord bot.
- [Entellogram](https://github.com/vlemazza/entellogram) - A Telegram bot.

## Features

- Extract posts and media from URLs found in text messages.
- Support multiple social platforms.
- Normalize URLs from supported alternative frontends.
- Handle multiple URLs in a message independently.

## Supported platforms

- Twitter
- Bluesky
- TikTok
- Instagram
- Reddit
- Bilibili
- Pixiv
- Archive of Our Own
- Poipiku
- Tumblr
- Pinterest
- YouTube
- Hacker News

## Requirements

- Java 25
- Maven
- `gallery-dl`
- `yt-dlp`
- `ffmpeg`

## Usage

EntelloCore provides a shared interface for extracting content from text messages.

```
List<TextExtractionOutcome> outcomes =
entelloCore.extractFromText(message);
```

Each `TextExtractionOutcome` represents the result of processing a URL found in the input text.

Successfully extracted content is represented by `ExtractedPost` objects, which provide the metadata and media associated with the original post.

## Project structure

`entellocore` handles extraction and provides shared models. Applications built on it manage their own messaging integrations and choose how to display the extracted content.

## Configuration

EntelloCore uses external configuration files and environment variables to customize media download behavior at runtime.

### gallery-dl

EntelloCore loads the `gallery-dl` configuration from the absolute path specified by the `GALLERY_DL_CONFIG` environment variable.

Configuration template is provided in:

```text
config/gallery-dl.conf.example
```

Copy this template to the shared configuration directory, rename it to `gallery-dl.conf`, and configure the required credentials and cookie file paths.

Set `GALLERY_DL_CONFIG` to the absolute path of the configuration file inside the container:

```env
GALLERY_DL_CONFIG=/app/config/gallery-dl.conf
```

### yt-dlp

The maximum allowed video duration for downloads handled by `yt-dlp` is defined by `YTDLP_MAX_VIDEO_DURATION_SECONDS` environment variable.

If the variable is missing or contains an invalid value, EntelloCore defaults to `600` seconds (10 minutes).

```env
YTDLP_MAX_VIDEO_DURATION_SECONDS=600
```

### Shared configuration directory

Entelloverse applications use the same configuration directory. Both applications mount the shared host-side `config/` directory at `/app/config` inside their containers.

The directory should have the following structure:

```text
config/
├── gallery-dl.conf
└── session/
    ├── cookies-instagram.txt
    └── ...
```