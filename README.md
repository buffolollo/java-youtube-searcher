# Java YouTube Searcher

A Java application that searches YouTube videos using the YouTube Internal API (youTubei).

## Project Structure

```
java-youtube-searcher/
├── src/
│   └── main/
│       └── java/
│           └── it/
│               └── buffolollo/
│                   ├── Main.java          # Entry point / demo class
│                   ├── YouTubeSearcher.java  # Core YouTube search logic
│                   ├── VideoDetails.java   # Video metadata model
│                   ├── Thumbnail.java      # Thumbnail representation
│                   └── Tools.java          # JSON parsing utilities
├── pom.xml                              # Maven project configuration
├── test.json                            # Test data
├── compile.sh                           # Compilation script
└── .gitignore
```

## Features

- Search YouTube videos by name/title
- Extract video details including:
  - Title
  - Description
  - Channel name
  - Thumbnails (multiple sizes with URLs)
  - Duration (supports mm:ss and hh:mm:ss formats)
  - View count
  - Video ID
- Configurable maximum number of results
- Uses Java's built-in `HttpClient` (Java 11+)
- Gson library for JSON parsing

## Prerequisites

- Java 17 (or as configured in `pom.xml`)
- Maven 3.6+
- Internet access to YouTube API

## Dependencies

The project uses the following libraries (defined in `pom.xml`):

- **Gson** (Google) - JSON parsing: `2.11.0`
- **Jsoup** - HTML parsing: `1.18.1`
- **JUnit** - Testing: `4.11`

## Usage

### Running the Application

```bash
# Compile and run via Maven
mvn compile
mvn exec:java -Dexec.mainClass="it.buffolollo.Main"

# Or run directly with the compiled JAR
java -jar target/YoutubeSearcher.jar
```

### How It Works

The `Main` class demonstrates the search functionality:

1. Creates a `YouTubeSearcher` instance with a max results limit
2. Searches for predefined video names using `searchByVideoName()`
3. Prints each result's title and duration
4. Measures and displays execution time per search
5. Reports total and average execution time

The `YouTubeSearcher` class sends POST requests to YouTube's internal API (`/youtubei/v1/search`) with a JSON payload containing the search query. It then parses the JSON response to extract video metadata.

## API Usage

The search method takes a video name/query and returns an `ArrayList<VideoDetails>`:

```java
YouTubeSearcher searcher = new YouTubeSearcher(10); // max 10 results
ArrayList<VideoDetails> results = searcher.searchByVideoName("never gonna give you up");
```

Each `VideoDetails` object contains:
- `getTitle()` - Video title
- `getDescription()` - Video description
- `getChannelName()` - Channel name
- `getThumbnails()` - Array of `Thumbnail` objects (height, width, URL)
- `getDuration()` - Duration in seconds
- `getViews()` - View count
- `getVideoID()` - YouTube video ID

## Building

```bash
mvn clean install
```

This compiles the code, runs tests, and creates a JAR file in `target/YoutubeSearcher.jar`.

## License

This project is open source. See the repository for license details.