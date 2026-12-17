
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

```http
GET /author/history?authorName={authorName}
```

For example, with the application running locally:

```text
http://localhost:8080/author/history?authorName=epaga
```

Or call it with curl:

```shell
curl "http://localhost:8080/author/history?authorName=epaga"
```

## Assessment notes

Authentication and authorization were not implemented because security is out of scope for this assessment.

I used GitHub Copilot suggestions while developing the solution and implemented the idea myself. I also used Claude to brush up on pagination and some bug suggestions. Later, I used Copilot Agent to help debug the application, add unit tests, and push the code to GitHub.
