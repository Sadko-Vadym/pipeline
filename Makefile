APP_NAME=pipeline-app
VERSION?=1.0.0
TARGETOS?=linux
TARGETARCH?=amd64
REGISTRY?=docker.io

format:
	gofmt -s -w ./

lint:
	golint

test:
	go test -v ./...

get:
	go get

build: format get
	CGO_ENABLED=0 GOOS=${TARGETOS} GOARCH=${TARGETARCH} go build -v -o ${APP_NAME}-${TARGETOS}-${TARGETARCH} -ldflags "-X main.Version=${VERSION}"

image:
	docker build . -t ${REGISTRY}/${APP_NAME}:${VERSION}-${TARGETARCH} --build-arg TARGETARCH=${TARGETARCH}

push:
	docker push ${REGISTRY}/${APP_NAME}:${VERSION}-${TARGETARCH}

clean:
	rm -rf ${APP_NAME}-*
	docker rmi -f ${REGISTRY}/${APP_NAME}:${VERSION}-${TARGETARCH} || true

