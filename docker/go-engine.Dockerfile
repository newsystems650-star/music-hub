FROM golang:1.21-alpine AS builder
WORKDIR /app
COPY go.mod ./
RUN go mod download
COPY . .
RUN CGO_ENABLED=0 GOOS=linux go build -o /bin/server ./cmd/server

FROM alpine:latest
WORKDIR /root/
COPY --from=builder /bin/server .
EXPOSE 8080
CMD ["./server"]
