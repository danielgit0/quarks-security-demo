# Quarkus Security Demo

A backend service demonstrating the powerful capabilities of **Quarkus**. This project serves as a comprehensive reference for building secure, API-first microservices using industry standards like **Keycloak**, **OpenAPI**, and **Hibernate ORM with Panache**.

## 🌟 Key Features

- **🔒 Advanced Security**: Secured by Keycloak using OpenID Connect (OIDC) and Keycloak Authorization. The project utilizes Quarkus DevServices to automatically spin up a fully configured Keycloak container with a custom realm (`demo.json`) for local development.
- **📜 API-First Design**: Driven by an OpenAPI 3.1 specification (`openapi/openapi.yml`). Automated JAX-RS interface and model generation via the `openapi-generator-gradle-plugin`. Spec linting and bundling are handled by `redocly` seamlessly integrated into the Gradle build.
- **🗄️ Database Management**: Connects to a PostgreSQL database using JDBC. Database schema migrations are handled automatically with **Flyway**, while data access is simplified using **Hibernate ORM with Panache**.
- **🩺 Observability & Documentation**: Includes SmallRye Health for monitoring and SmallRye OpenAPI. The built-in Swagger UI is pre-configured with OAuth2 to seamlessly authenticate against the local Keycloak instance.
- **⚡ Developer Experience**: Zero-config local infrastructure using Quarkus DevServices. Running in dev mode automatically starts Keycloak and PostgreSQL containers.

## 🛠️ Prerequisites

- **Java 25**
- **Docker** or **Podman** (required for Quarkus DevServices)
- Node.js (downloaded automatically by Gradle for OpenAPI tooling)

## 🚀 Getting Started

### Running in Dev Mode

You can run your application in dev mode that enables live coding and automatically starts the required services (PostgreSQL and Keycloak):

```shell script
./gradlew quarkusDev
```

Once started:
- The backend API runs on `http://localhost:8081`
- **Quarkus Dev UI** is available at `http://localhost:8081/q/dev/`
- **Swagger UI** is available at `http://localhost:8081/q/swagger-ui/` (Fully integrated with Keycloak OAuth2 login)
- Keycloak is available at `http://localhost:8080`
- PostgreSQL is running on port `5432`

### OpenAPI & Code Generation

The API is defined in `openapi/openapi.yml`. During the build process, the OpenAPI specification is:
1. Linted using Redocly.
2. Bundled into a single file and placed in `META-INF`.
3. Processed by `openapi-generator` to generate JAX-RS interfaces and data models in `build/src-gen`.

If you change the OpenAPI spec, simply run the build or dev mode again to regenerate the sources.

## 📦 Packaging and Running

The application can be packaged using:

```shell script
./gradlew build
```

It produces the `quarkus-run.jar` file in the `build/quarkus-app/` directory. Be aware that it’s not an _über-jar_ as the dependencies are copied into the `build/quarkus-app/lib/` directory.

The application is now runnable using:
```shell script
java -jar build/quarkus-app/quarkus-run.jar
```

### Creating a Native Executable

You can create a native executable using:

```shell script
./gradlew build -Dquarkus.native.enabled=true -Dquarkus.native.container-build=true
```

The application is specifically configured to build native executables using a container:
- **Container Runtime**: Podman
- **Platforms**: `linux/amd64,linux/arm64/v8`
- **Builder Image**: `quay.io/quarkus/ubi9-quarkus-mandrel-builder-image:jdk-25`
- **Memory Limit**: Up to 10g (`native-image-xmx`)

You can then execute your native executable with: `./build/demo-backend-1.1.0-runner`

## ☁️ Kubernetes Configuration

This project uses the `quarkus-kubernetes` extension to automatically generate Kubernetes manifests during the build process. The manifests are output to `build/kubernetes/` and are configured with:
- **Namespace**: `demo`
- **Replicas**: `2`
- **Ingress**: Exposed at `backend.demo.com` with TLS enabled (using `tls-secret-demo`).
- **Environment**: Automatically injects secrets (`db-secret`, `kc-secret`) and config maps (`db-config`, `kc-config`).

Example Kubernetes secrets and config maps creation for deploying the application:

```shell
kubectl -n demo create configmap db-config \
  --from-literal='DATASOURCE_JDBC_MAX_SIZE=10'

kubectl -n demo create secret generic db-secret \
  --from-literal='DATASOURCE_USERNAME=username' \
  --from-literal='DATASOURCE_PASSWORD=password' \
  --from-literal='DATASOURCE_JDBC_URL=jdbc:postgresql://postgres-host:5432/my_db?sslmode=require'

kubectl -n demo create configmap kc-config \
  --from-literal='KEYCLOAK_ADMIN_CLIENT_SERVER_URL=https://sso.demo.com' \
  --from-literal='KEYCLOAK_ADMIN_CLIENT_REALM=demo' \
  --from-literal='OIDC_AUTH_SERVER_URL=https://sso.demo.com/realms/demo' \
  --from-literal='OIDC_TOKEN_ISSUER=https://sso.demo.com/realms/demo'

kubectl -n demo create secret generic kc-secret \
  --from-literal='OIDC_CLIENT_ID=id' \
  --from-literal='OIDC_CREDENTIALS_SECRET=secret' \
  --from-literal='KEYCLOAK_ADMIN_CLIENT_CLIENT_ID=id' \
  --from-literal='KEYCLOAK_ADMIN_CLIENT_CLIENT_SECRET=secret'
```
