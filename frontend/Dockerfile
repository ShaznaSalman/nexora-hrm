# Build
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

# Serve with nginx; /api is forwarded to the backend (API_UPSTREAM)
FROM nginx:1.27-alpine
ENV API_UPSTREAM=http://backend:8080 PORT=80
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
