-- Must match SPRING_DATASOURCE_USERNAME / SPRING_DATASOURCE_PASSWORD in compose.yaml and application.yaml
CREATE USER user_service_user WITH PASSWORD 'password';
CREATE DATABASE user_service OWNER user_service_user;