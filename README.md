# Weather Service Backend

## Description
`weather-service-be` is a Spring Boot REST API that returns weather data (temperature and wind speed) for a city.

The service calls multiple external weather providers in priority order, caches fresh responses, and falls back to a "last known good" cached response when providers are temporarily unavailable.

## Architecture

### High-Level Components
1. `WeatherController` exposes `GET /v1/weather`.
2. `WeatherService` orchestrates provider calls, fresh-cache reads, and last-good fallback.
3. `WeatherProviderExecutor` tries providers in order:
   - `WeatherStackProvider` (`@Order(1)`)
   - `OpenWeatherProvider` (`@Order(2)`)
4. `WeatherCacheFacade` manages the last-good cache entry.
5. Cache backend:
   - `simple` in-memory cache (default)
   - `redis` (optional)

### Component Diagram
```mermaid
flowchart LR
    A[Client] --> B[WeatherController]
    B --> C[WeatherService]
    C --> D[weather-fresh cache]
    C --> E[WeatherProviderExecutor]
    E --> F[WeatherStackProvider]
    E --> G[OpenWeatherProvider]
    F --> H[WeatherStack API]
    G --> I[OpenWeather API]
    C --> J[WeatherCacheFacade]
    J --> K[weather-last-good cache]
```

## Sequence Diagram
```mermaid
sequenceDiagram
    participant Client
    participant Controller as WeatherController
    participant Service as WeatherService
    participant FreshCache as weather-fresh cache
    participant Executor as WeatherProviderExecutor
    participant WS as WeatherStackProvider
    participant OW as OpenWeatherProvider
    participant LastGood as weather-last-good cache

    Client->>Controller: GET /v1/weather?city=melbourne
    Controller->>Service: getWeather(city)
    Service->>FreshCache: Lookup city (Cacheable)
    alt Fresh cache hit
        FreshCache-->>Service: WeatherResponse
        Service-->>Controller: WeatherResponse
        Controller-->>Client: 200 OK
    else Fresh cache miss
        Service->>Executor: fetch(city)
        Executor->>WS: fetch(city)
        alt WeatherStack success
            WS-->>Executor: WeatherData
        else WeatherStack failed
            WS-->>Executor: ProviderUnavailableException
            Executor->>OW: fetch(city)
            OW-->>Executor: WeatherData or exception
        end
        alt Any provider succeeded
            Executor-->>Service: WeatherData
            Service->>LastGood: saveLastGood(city, response)
            Service-->>Controller: WeatherResponse
            Controller-->>Client: 200 OK
        else All providers failed
            Service->>LastGood: getLastGood(city)
            alt Last-good cache exists
                LastGood-->>Service: WeatherResponse
                Service-->>Controller: Cached response
                Controller-->>Client: 200 OK (stale fallback)
            else No fallback available
                Service-->>Controller: WeatherUnavailableException
                Controller-->>Client: 503 Service Unavailable
            end
        end
    end
```

## Prerequisites
1. Java 21
2. Maven (3.9+ recommended)

Optional:
1. Redis (only if you set `spring.cache.type=redis`)

## Clone the Repository
```powershell
git clone https://github.com/your-username/weather-service-be.git
cd weather-service-be
```

## Configuration
This service uses two weather providers and expects both API keys from environment variables:
- Weatherstack (`WEATHERSTACK_API_KEY`)
- OpenWeather (`OPENWEATHER_API_KEY`)

If you do not have accounts yet, create them first and generate API keys:
- Weatherstack: https://weatherstack.com/
- OpenWeather: https://openweathermap.org/

Default application configuration is in `src/main/resources/application.yaml`.

## Before Running the Service
1. Create provider accounts and generate API keys:
   - Weatherstack: https://weatherstack.com/
   - OpenWeather: https://openweathermap.org/
2. Add both keys to environment variables in your shell.

Windows PowerShell:
```powershell
$env:WEATHERSTACK_API_KEY="your_weatherstack_key"
$env:OPENWEATHER_API_KEY="your_openweather_key"
```

Windows Command Prompt:
```cmd
set WEATHERSTACK_API_KEY=your_weatherstack_key
set OPENWEATHER_API_KEY=your_openweather_key
```

macOS (zsh/bash):
```bash
export WEATHERSTACK_API_KEY="your_weatherstack_key"
export OPENWEATHER_API_KEY="your_openweather_key"
```

3. Start the service using one of the run commands below.

## Build / Compile
Using Maven Wrapper (recommended):

```powershell
.\mvnw.cmd clean compile
```

Using system Maven:

```powershell
mvn clean compile
```

## Run the Spring Boot App
Using Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Using packaged JAR:

```powershell
.\mvnw.cmd clean package
java -jar target/weather-service-be-0.0.1-SNAPSHOT.jar
```

App default URL:
- `http://localhost:8080`

Example request:

```powershell
curl "http://localhost:8080/v1/weather?city=melbourne"
```

OpenAPI / Swagger UI:
- `http://localhost:8080/swagger-ui/index.html`
