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

A load testing script is available at:

```
./test
```

The test script sends multiple HTTP requests to the load balancer and measures performance.

Make sure the scripts are executable:

```bash
chmod +x run
chmod +x test
```