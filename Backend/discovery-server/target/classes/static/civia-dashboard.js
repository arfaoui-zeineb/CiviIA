
const expectedServices = [
    { name: "CITIZEN-ENGAGEMENT-SERVICE", port: 8083 },
    { name: "INFRASTRUCTURE-SERVICE", port: 8082 },
    { name: "INTERVENTION-SERVICE", port: 8085 },
    { name: "MUNICIPAL-COMMUNICATION-EVENTS-SERVICE", port: 8081 },
    { name: "REPORT-SERVICE", port: 8086 },
    { name: "RESOURCE-LOGISTICS-SERVICE", port: 8087 },
    { name: "API-GATEWAY", port: 8090, centralSwagger: true }
];

const serviceList = document.getElementById("service-list");
const totalElement = document.getElementById("total");
const healthyElement = document.getElementById("healthy");
const unavailableElement = document.getElementById("unavailable");
const lastUpdated = document.getElementById("last-updated");

async function loadServices() {
    try {
        const response = await fetch("/eureka/apps", {
            headers: { "Accept": "application/json" }
        });

        if (!response.ok) {
            throw new Error("Eureka returned HTTP " + response.status);
        }

        const data = await response.json();

        let applications = data.applications?.application || [];

        if (!Array.isArray(applications)) {
            applications = [applications];
        }

        let healthy = 0;
        let unavailable = 0;

        serviceList.innerHTML = "";

        expectedServices.forEach(expected => {
            const application = applications.find(
                app => app.name?.toUpperCase() === expected.name
            );

            let instance = application?.instance;

            if (Array.isArray(instance)) {
                instance = instance[0];
            }

            const status = instance?.status?.toUpperCase() || "DOWN";
            const isUp = status === "UP";

            if (isUp) {
                healthy++;
            } else {
                unavailable++;
            }

            const card = document.createElement("article");
            card.className = "service-card";

            const details = document.createElement("div");

            const name = document.createElement("div");
            name.className = "service-name";
            name.textContent = expected.name;

            const meta = document.createElement("div");
            meta.className = "service-meta";
            meta.textContent =
                "Host: " + (instance?.hostName || "Not registered") +
                " · Port: " + expected.port;

            details.append(name, meta);

            // Swagger link
            const swaggerLink = document.createElement("a");
            swaggerLink.className = "swagger-link";
            swaggerLink.target = "_blank";
            swaggerLink.rel = "noopener noreferrer";

            if (expected.centralSwagger) {
                swaggerLink.textContent = "Central Swagger ↗";
                swaggerLink.href =
                    "http://localhost:8090/swagger-ui/index.html";
            } else {
                swaggerLink.textContent = "Swagger ↗";
                swaggerLink.href =
                    `http://localhost:${expected.port}/swagger-ui/index.html`;
            }

            card.append(details, swaggerLink);

            // Service status
            const badge = document.createElement("span");
            badge.className = "status " + (isUp ? "up" : "down");
            badge.textContent = status;

            card.appendChild(badge);
            serviceList.appendChild(card);
        });

        totalElement.textContent = expectedServices.length;
        healthyElement.textContent = healthy;
        unavailableElement.textContent = unavailable;

        lastUpdated.textContent =
            "Last updated: " + new Date().toLocaleTimeString();

    } catch (error) {
        serviceList.innerHTML =
            '<p class="loading">Unable to contact Eureka: ' +
            error.message + '</p>';
    }
}

document.getElementById("refresh").addEventListener("click", loadServices);

loadServices();
setInterval(loadServices, 10000);
