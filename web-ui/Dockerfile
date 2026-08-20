FROM node:20-alpine AS build
WORKDIR /app
COPY package.json package-lock.json* ./
RUN npm install
COPY . .
ARG VITE_SHOW_API=http://localhost:8081
ARG VITE_BOOKING_API=http://localhost:8182
ENV VITE_SHOW_API=$VITE_SHOW_API
ENV VITE_BOOKING_API=$VITE_BOOKING_API
RUN npm run build

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
