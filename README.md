# 𝐦𝐚𝐯𝐞𝐧-𝐩𝐫𝐨𝐣𝐞𝐜𝐭𝟐

## Steps

### 1. Download and Extract Apache Tomcat
- Download the Apache Tomcat `.tar.gz` file.
- Extract the downloaded archive.
- Open Terminal and navigate to the extracted Tomcat folder.

### 2. Give Execute Permission to Shell Scripts

Run the following command:

```bash
chmod +x bin/*.sh
```

### 3. Start Apache Tomcat

Run the following command:

```bash
./bin/catalina.sh run
```

### 4. Change Maven Packaging from JAR to WAR

In `pom.xml`, change the packaging to:

```xml
<packaging>war</packaging>
```

### 5. Configure the WAR File Name

Inside the `<build>` section of `pom.xml`, add:

```xml
<build>
    <finalName>servlet-crud-app</finalName>
</build>
```

### 6. Generate the WAR File

Run the following Maven command:

```bash
mvn clean package
```

The generated WAR file will be available at:

```text
target/servlet-crud-app.war
```

### 7. Deploy the WAR File to Tomcat

Copy `servlet-crud-app.war` from the project's `target` folder into Tomcat's `webapps` folder.

Example destination:

```text
/Users/swasthikbhat/Documents/apache-tomcat-11.0.27/webapps/
```

### 8. Change the Default Tomcat Port

Open:

```text
apache-tomcat-11.0.27/conf/server.xml
```

Find the HTTP Connector configuration and change the port to `8081`:

```xml
<Connector
    executor="tomcatThreadPool"
    port="8081"
    protocol="HTTP/1.1"
    connectionTimeout="20000"
    redirectPort="8443"
/>
```

Save the file and restart Tomcat.

### 9. Access the Servlet Application

Open the following URL in your browser or Postman:

```text
http://localhost:8081/servlet-crud-app/users
```

**URL Breakdown:**
- `8081` – Tomcat HTTP port.
- `servlet-crud-app` – WAR file name / application context path.
- `/users` – Servlet URL mapping.
