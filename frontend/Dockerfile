FROM node:22-alpine

WORKDIR /app

COPY package*.json .npmrc ./
RUN npm ci

COPY . .

EXPOSE 4200

CMD ["npm", "start", "--", "--host", "0.0.0.0", "--poll", "2000"]
