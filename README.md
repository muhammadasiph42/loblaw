# Author History API

A Spring Boot REST API that returns an author's profile description and article titles from the HackerRank JSON Mock API.

## Requirements

- Java 17 or later
- Internet access so the application can call `https://jsonmock.hackerrank.com/api`

Maven is not required; this project includes the Maven Wrapper.

## Run locally

From the project root:

```shell
./mvnw spring-boot:run
```

On Windows PowerShell, use:

```powershell
.\mvnw.cmd spring-boot:run
```

The application listens on port `8080` by default. To use another port, set `server.port` in `src/main/resources/application.properties`, for example:

```properties
server.port=8081
```

The upstream API base URL is currently configured in `HttpClientConfig`.

## API

### Get an author's history

```http
GET /author/history?authorName={authorName}
```

For example, with the application running locally:

```shell
curl -i "http://localhost:8080/author/history?authorName=epaga"
```

PowerShell users can call `curl.exe` explicitly:

```powershell
curl.exe -i "http://localhost:8080/author/history?authorName=giorgi"
```

The response is a JSON array of strings. It contains the author's non-blank `about` text (if present), followed by article titles. For each article, `title` is preferred; `story_title` is used when the title is absent or blank. Article pages are fetched according to the upstream response's `total_pages`.

An empty result is returned as `[]` if the upstream user record or its data is missing or empty. A missing or blank `authorName` returns `400 Bad Request`. The application makes live requests to the external API, so upstream/network errors can affect the request.

## Security

Authentication is currently disabled: all requests are permitted and CSRF protection is disabled to simplify local testing. This is for development/testing only; do not expose or deploy the application with this configuration as-is.

## Build and test

Run the test suite:

```shell
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```
