FROM node:20
WORKDIR /app/frontend

# Copy package.json and install deps
COPY ./package*.json ./
RUN npm ci

# Copy source
COPY ./ ./

# Expose Vite dev server port
EXPOSE 5173

# Run dev server (with hot reload)
CMD ["npm","run","dev","--","--host","0.0.0.0"]
