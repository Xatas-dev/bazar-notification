FROM gcr.io/distroless/base-debian13:nonroot

WORKDIR /application
COPY --chmod=755 build/native/nativeCompile/bazar-notification ./bazar-notification

USER nonroot
EXPOSE 8080 8090
ENTRYPOINT ["/application/bazar-notification"]
