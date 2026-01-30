const puppeteer = require('puppeteer');

/**
 * WebTestingAgent: A controlled headless browser agent for security research.
 */
class WebTestingAgent {
    constructor(whitelist = []) {
        this.whitelist = whitelist;
        this.browser = null;
        this.page = null;
    }

    /**
     * Initialize the browser session.
     */
    async initialize() {
        this.browser = await puppeteer.launch({
            headless: "new",
            args: ['--no-sandbox', '--disable-setuid-sandbox']
        });
        this.page = await this.browser.newPage();
        console.log('[AGENT] Web agent initialized.');
    }

    /**
     * Navigate to a URL if it is within the authorized scope.
     */
    async navigateTo(url) {
        if (!this.isAuthorized(url)) {
            console.error(`[SECURITY] Out-of-scope navigation blocked: ${url}`);
            return { success: false, error: 'Out-of-scope' };
        }

        try {
            await this.page.goto(url, { waitUntil: 'networkidle2' });
            const title = await this.page.title();
            console.log(`[AUDIT] Navigated to: ${url} (${title})`);
            return { success: true, url, title };
        } catch (err) {
            console.error(`[ERROR] Navigation failed: ${err.message}`);
            return { success: false, error: err.message };
        }
    }

    /**
     * Check if the domain is present in the research whitelist.
     */
    isAuthorized(url) {
        try {
            const targetHost = new URL(url).hostname;
            return this.whitelist.some(authorizedHost =>
                targetHost === authorizedHost || targetHost.endsWith('.' + authorizedHost)
            );
        } catch (e) {
            return false;
        }
    }

    /**
     * Capture a DOM snapshot or network metadata.
     */
    async collectDiagnostics() {
        if (!this.page) return null;
        return {
            url: this.page.url(),
            title: await this.page.title(),
            cookies: await this.page.cookies(),
            // In production, mask sensitive values in cookies
        };
    }

    async shutdown() {
        if (this.browser) {
            await this.browser.close();
            console.log('[AGENT] Web agent session terminated.');
        }
    }
}

module.exports = WebTestingAgent;
