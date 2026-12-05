const expectedServices = [
    {
        name: "CITIZEN-ENGAGEMENT-SERVICE",
        label: "Espace citoyens",
        port: 8083,
        database: "MySQL",
        icon: "C",
        swagger: "/swagger-ui.html"
    },
    {
        name: "INFRASTRUCTURE-SERVICE",
        label: "Infrastructure urbaine",
        port: 8182,
        database: "MongoDB",
        icon: "I",
        swagger: "/swagger-ui.html"
    },
    {
        name: "INTERVENTION-SERVICE",
        label: "Interventions",
        port: 8085,
        database: "MySQL",
        icon: "A",
        swagger: "/swagger-ui.html"
    },
    {
        name: "MUNICIPAL-COMMUNICATION-EVENTS-SERVICE",
        label: "Communication & événements",
        port: 8081,
        database: "PostgreSQL",
        icon: "M",
        swagger: "/swagger-ui.html"
    },
    {
        name: "REPORT-SERVICE",
        label: "Signalements",
        port: 8086,
        database: "PostgreSQL",
        icon: "S",
        swagger: "/swagger-ui.html"
    },
    {
        name: "RESOURCE-LOGISTICS-SERVICE",
        label: "Ressources & logistique",
        port: 8087,
        database: "MySQL",
        icon: "R",
        swagger: "/swagger-ui.html"
    },
    {
        name: "URBAN-INSIGHTS-PREDICTION-SERVICE",
        label: "Analyses urbaines",
        port: 8088,
        database: "MySQL",
        icon: "U",
        swagger: "/swagger-ui/index.html",
        note: "API métier en préparation"
    },
    {
        name: "API-GATEWAY",
        label: "Passerelle API",
        port: 8090,
        database: "Routage Eureka",
        icon: "↗",
        swagger: "/swagger-ui.html",
        centralSwagger: true
    }
];

const serviceList = document.getElementById("service-list");
const totalElement = document.getElementById("total");
const healthyElement = document.getElementById("healthy");
const unavailableElement = document.getElementById("unavailable");
const lastUpdated = document.getElementById("last-updated");
const refreshButton = document.getElementById("refresh");

function createServiceCard(expected, instance) {
    const status = instance?.status?.toUpperCase() || "DOWN";
    const isUp = status === "UP";
    const card = document.createElement("article");
    card.className = "service-card";

    const top = document.createElement("div");
    top.className = "service-card-top";

    const identity = document.createElement("div");
    identity.className = "service-identity";

    const icon = document.createElement("span");
    icon.className = "service-icon";
    icon.setAttribute("aria-hidden", "true");
    icon.textContent = expected.icon;

    const copy = document.createElement("div");
    copy.className = "service-copy";

    const name = document.createElement("div");
    name.className = "service-name";
    name.textContent = expected.label;

    const meta = document.createElement("div");
    meta.className = "service-meta";

    const address = document.createElement("span");
    address.textContent = `localhost:${expected.port}`;
    meta.appendChild(address);

    if (expected.note) {
        const note = document.createElement("span");
        note.textContent = expected.note;
        meta.appendChild(note);
    }

    copy.append(name, meta);
    identity.append(icon, copy);

    const statusBadge = document.createElement("span");
    statusBadge.className = `status ${isUp ? "up" : "down"}`;
    statusBadge.textContent = isUp ? "EN LIGNE" : "HORS LIGNE";
    statusBadge.setAttribute("aria-label", `État : ${statusBadge.textContent}`);
    top.append(identity, statusBadge);

    const bottom = document.createElement("div");
    bottom.className = "service-bottom";

    const database = document.createElement("span");
    database.className = "database-tag";
    database.textContent = expected.database;

    const swagger = document.createElement("a");
    swagger.className = "swagger-link";
    swagger.href = `${window.location.protocol}//${window.location.hostname}:${expected.port}${expected.swagger}`;
    swagger.target = "_blank";
    swagger.rel = "noopener noreferrer";
    swagger.textContent = expected.centralSwagger ? "Swagger central ↗" : "Swagger ↗";
    swagger.setAttribute("aria-label", `Ouvrir Swagger pour ${expected.label} dans un nouvel onglet`);

    bottom.append(database, swagger);
    card.append(top, bottom);

    return { card, isUp };
}

async function loadServices() {
    refreshButton.disabled = true;
    serviceList.setAttribute("aria-busy", "true");

    try {
        const response = await fetch("/eureka/apps", {
            headers: { Accept: "application/json" },
            cache: "no-store"
        });

        if (!response.ok) {
            throw new Error(`Le registre Eureka répond avec le code HTTP ${response.status}.`);
        }

        const data = await response.json();
        let applications = data.applications?.application || [];

        if (!Array.isArray(applications)) {
            applications = [applications];
        }

        const cards = expectedServices.map((expected) => {
            const application = applications.find(
                (registered) => registered.name?.toUpperCase() === expected.name
            );
            let instance = application?.instance;

            if (Array.isArray(instance)) {
                instance = instance[0];
            }

            return createServiceCard(expected, instance);
        });

        const healthy = cards.filter((result) => result.isUp).length;
        serviceList.replaceChildren(...cards.map((result) => result.card));
        totalElement.textContent = String(expectedServices.length);
        healthyElement.textContent = String(healthy);
        unavailableElement.textContent = String(expectedServices.length - healthy);
        lastUpdated.textContent = `Actualisé à ${new Date().toLocaleTimeString("fr-FR")}`;
        lastUpdated.parentElement.classList.remove("is-error");
    } catch (error) {
        const message = document.createElement("p");
        message.className = "empty-state";
        message.setAttribute("role", "alert");
        message.textContent = error instanceof Error
            ? error.message
            : "Impossible de joindre le registre Eureka.";
        serviceList.replaceChildren(message);
        lastUpdated.textContent = "Registre indisponible";
        lastUpdated.parentElement.classList.add("is-error");
    } finally {
        serviceList.setAttribute("aria-busy", "false");
        refreshButton.disabled = false;
    }
}

refreshButton.addEventListener("click", loadServices);
loadServices();
window.setInterval(loadServices, 10000);
