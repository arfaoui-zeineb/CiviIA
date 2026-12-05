<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="theme-color" content="#f5f7fb">
    <meta name="description" content="Tableau de bord local des microservices CiviIA et de leurs documentations Swagger.">
    <title>CiviIA — Console des services</title>
    <link rel="stylesheet" href="/civia-dashboard.css">
</head>
<body>
<main class="dashboard">
    <header class="topbar">
        <a class="brand" href="/" aria-label="CiviIA — accueil">
            <span class="brand-mark" aria-hidden="true">C</span>
            <span class="brand-copy">
                <strong>CiviIA</strong>
                <span>CONSOLE DES SERVICES</span>
            </span>
        </a>
        <a class="registry-link" href="/eureka/apps" target="_blank" rel="noopener noreferrer">
            <span class="registry-dot" aria-hidden="true"></span>
            <span>Registre Eureka</span>
            <span aria-hidden="true">↗</span>
        </a>
    </header>

    <section class="hero" aria-labelledby="page-title">
        <div class="hero-copy">
            <p class="eyebrow"><span aria-hidden="true">✳</span> ENVIRONNEMENT LOCAL</p>
            <h1 id="page-title">Vos services,<br><span>en un seul endroit.</span></h1>
            <p class="hero-description">
                Surveillez leur disponibilité et ouvrez directement la documentation
                Swagger pour essayer les API.
            </p>
            <a class="hero-link" href="#services">Explorer les services <span aria-hidden="true">↓</span></a>
        </div>
        <div class="hero-art" aria-hidden="true">
            <div class="orbit orbit-one"></div>
            <div class="orbit orbit-two"></div>
            <div class="orbit orbit-three"></div>
            <div class="hero-core">C</div>
            <span class="orbit-node node-one"></span>
            <span class="orbit-node node-two"></span>
            <span class="orbit-node node-three"></span>
        </div>
    </section>

    <section class="overview" aria-label="État des services">
        <article class="overview-card">
            <span class="overview-icon icon-total" aria-hidden="true">▦</span>
            <div><p>Services suivis</p><strong id="total">—</strong></div>
            <span class="overview-hint">microservices</span>
        </article>
        <article class="overview-card">
            <span class="overview-icon icon-up" aria-hidden="true">✓</span>
            <div><p>Opérationnels</p><strong class="text-green" id="healthy">—</strong></div>
            <span class="overview-hint">prêts à répondre</span>
        </article>
        <article class="overview-card">
            <span class="overview-icon icon-down" aria-hidden="true">!</span>
            <div><p>Indisponibles</p><strong class="text-red" id="unavailable">—</strong></div>
            <span class="overview-hint">à vérifier</span>
        </article>
    </section>

    <section class="services-section" id="services" aria-labelledby="services-title">
        <div class="section-heading">
            <div>
                <p class="eyebrow section-eyebrow">PLATEFORME</p>
                <h2 id="services-title">Services de l’application</h2>
                <p class="section-description">La disponibilité est actualisée automatiquement toutes les 10 secondes.</p>
            </div>
            <button class="refresh-button" id="refresh" type="button">
                <span class="refresh-icon" aria-hidden="true">↻</span>
                Actualiser
            </button>
        </div>

        <div class="service-list" id="service-list" aria-live="polite" aria-busy="true">
            <p class="loading">Connexion au registre des services…</p>
        </div>
    </section>

    <footer class="footer">
        <a class="footer-brand" href="/" aria-label="CiviIA, retour en haut">Civi<span>IA</span></a>
        <p>Environnement local · Eureka Discovery Server</p>
        <p class="updated-label"><span class="updated-dot" aria-hidden="true"></span><span id="last-updated">En attente d’actualisation</span></p>
    </footer>
</main>
<script src="/civia-dashboard.js?v=2" defer></script>
</body>
</html>
