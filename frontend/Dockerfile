# --- STAGE 1: The "Builder" ---
# Use a standard Node.js image to build the React application.
FROM node:18 AS builder

# Set the working directory inside the container.
WORKDIR /app

# Copy package.json and package-lock.json first to optimize Docker's layer caching.
COPY package*.json ./

# Install all project dependencies.
RUN npm install

# Copy the rest of the application source code into the container.
COPY . .

# --- THIS IS THE CORRECTED BUILD COMMAND ---
# Instead of using 'npm run build', we execute the 'vite' command directly
# using its full path. This bypasses potential npm script runner issues.
RUN ./node_modules/.bin/vite build


# --- STAGE 2: The "Final Production Image" ---
# Use a tiny, official NGINX image to serve the built files.
FROM nginx:1.25-alpine

# Copy the optimized static files from the 'builder' stage's /app/build directory
# into the NGINX web server's default public HTML directory.
COPY --from=builder /app/build /usr/share/nginx/html

# Tell Docker that the container will listen on port 80.
EXPOSE 80

# The default command for the nginx image is to start the server, so no custom ENTRYPOINT is needed.