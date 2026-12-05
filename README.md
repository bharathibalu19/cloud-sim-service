# Cloud Simulation Service (Java)

A small Java REST service that simulates cloud resources (virtual machines and storage buckets), with Docker, Kubernetes, CI/CD (GitHub Actions) and AWS ECS (Fargate) deployment files.

## What it demonstrates
- **Java and OOP:** abstract class `Resource`, subclasses `VirtualMachine` and `StorageBucket` (inheritance, polymorphism, encapsulation), enum for state, thread-safe service layer.
- **Web application / REST API:** JDK built-in HTTP server, JSON responses, input validation and error codes.
- **Docker:** multi-stage build, non-root user.
- **Kubernetes:** Deployment (2 replicas), Service, HorizontalPodAutoscaler, readiness and liveness probes, resource limits.
- **CI/CD:** GitHub Actions builds, tests, pushes the image to Amazon ECR and deploys to Amazon ECS.

## API
| Method | Path | Description |
|---|---|---|
| GET | `/health` | Health check |
| GET | `/resources` | List resources |
| POST | `/resources?type=vm&name=web&vcpus=2&memoryGb=4` | Create a VM |
| POST | `/resources?type=bucket&name=logs&sizeGb=100` | Create a bucket |
| POST | `/resources/{id}/start` and `/stop` | Change state |
| DELETE | `/resources/{id}` | Delete |
| GET | `/cost` | Hourly cost of running resources |

## Run locally (Java 21)
```bash
./scripts/build.sh test        # compile + run unit tests
./scripts/build.sh package     # builds out/app.jar
java -jar out/app.jar          # http://localhost:8080/health
```

## Docker
```bash
docker build -t cloud-sim-service:1.0 .
docker run -p 8080:8080 cloud-sim-service:1.0
```

## Kubernetes (minikube)
```bash
minikube start
minikube image load cloud-sim-service:1.0
kubectl apply -f k8s/
kubectl get pods
kubectl port-forward svc/cloud-sim-service 8080:80
curl localhost:8080/health
```

## CI/CD to AWS ECS (one-time setup)
1. Create an ECR repository `cloud-sim-service`, an ECS cluster and a Fargate service.
2. Fill in `<AWS_ACCOUNT_ID>` and `<AWS_REGION>` in `aws/ecs-task-definition.json`.
3. Create an IAM role for GitHub OIDC and save its ARN as the repo secret `AWS_ROLE_ARN`.
4. Push to `main`. The pipeline tests, builds, pushes and deploys.

## Measured results (fill in with your real numbers)
Run `./scripts/measure.sh` and record:

| Metric | Result |
|---|---|
| Unit tests passing | 9 / 9 |
| Docker image size | _____ MB |
| Container startup time | _____ s |
| Pipeline time (push to deployed) | _____ min |
