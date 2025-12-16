# Start your image with a node base image
# The /app directory should act as the main application directory
# Copy the app package and package-lock.json file
# Copy local directories to the current local directory of our docker image (/app)
# Install node packages, install serve, build the app, and remove dependencies at the end
# Start the app using serve command
FROM python:3.11-slim
WORKDIR /app
COPY . .
RUN pip install --no-cache-dir flask
RUN pip install --no-cache-dir flask_cors
EXPOSE 5000
CMD ["python", "main.py"] 