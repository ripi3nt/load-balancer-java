# Java Load Balancer

This project implements a simple HTTP load balancer written in Java.  
The load balancer distributes incoming HTTP requests across multiple worker instances and includes a periodic health-check mechanism.

The system is containerized using Docker and orchestrated using Docker Compose.

---

## Requirements

To run this project, you need:

- Java (to compile the applications)
- Docker
- Docker Compose

Make sure Docker and Docker Compose are installed and available in your system PATH.

---

## Build Instructions

Before starting the containers, you must compile both services:

1. Compile the **Load Balancer** project.
2. Compile the **Worker** project.
3. Place the resulting `.jar` files inside their respective directories:

```
./Load Balancer/
./Worker/
```

Each directory must contain its compiled `.jar` file so Docker can build the images correctly.

---

## Configuration

Application configuration is handled through the `.env` file.

You can configure:

- `PROXY_PORT` → The port exposed by the load balancer
- `WORKER_SCALE` → The number of worker instances to run

Example `.env`:

```
PROXY_PORT=8080
WORKER_SCALE=3
```

---

## Running the System

After compiling the `.jar` files and configuring the `.env` file:

```bash
./run.sh
```

This will:

- Build the Docker images
- Start the load balancer
- Start the configured number of worker instances
- Expose the load balancer on `PROXY_PORT`

You can access the system at:

```
http://localhost:<PROXY_PORT>
```

---
## Testing

A multithreaded Java load tester is available for stress testing the load balancer.

### Usage
```
java LoadTester [options]
```

### Options
| Flag         | Description           | Default   |
|--------------|-----------------------|-----------|
| `-a <addr>`  | Load balancer address | 127.0.0.1 |
| `-p <port>`  | Load balancer port    | 8080      |
| `-t <count>` | Number of threads     | 1         |

### Behavior
Each thread sends 1000 requests to the target. The total elapsed time is reported once all threads finish.

### Example
```
java LoadTester -a 127.0.0.1 -p 8080 -t 4
```