---
description: How to build and deploy the See application using Docker
---

# Deploying See Application

This guide explains how to build the Docker image and run the application locally or on a server.

## Prerequisites

- Docker installed on your machine or server.

## 1. Build the Docker Image

Run the following command in the project root directory to build the image:

```bash
docker build -t see-app .
```

- `-t see-app`: Tags the image with the name "see-app".
- `.`: Specifies the current directory as the build context.

## 2. Run the Container

Once the build is complete, start the container:

```bash
docker run -d -p 8080:80 --name see-container see-app
```

- `-d`: Runs the container in detached mode (in the background).
- `-p 8080:80`: Maps port 8080 on your host to port 80 inside the container.
- `--name see-container`: Assigns a name to the running container.

## 3. Access the Application

Open your browser and navigate to:

[http://localhost:8080](http://localhost:8080)

## 4. Manage the Container

- **Stop the container:**
  ```bash
  docker stop see-container
  ```
- **Remove the container:**
  ```bash
  docker rm see-container
  ```
- **View logs:**
  ```bash
  docker logs see-container
  ```
