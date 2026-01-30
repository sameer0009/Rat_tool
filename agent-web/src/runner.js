const WebTestingAgent = require('./index');

async function runDemo() {
    // Example authorized scope from bug bounty program
    const authorizedScope = ['example.com', 'test-app.local'];
    const agent = new WebTestingAgent(authorizedScope);

    await agent.initialize();

    // Test authorized navigation
    await agent.navigateTo('https://example.com');
    const diagnostics = await agent.collectDiagnostics();
    console.log('[AUDIT] Collected Diagnostics:', diagnostics);

    // Test unauthorized navigation (should fail)
    await agent.navigateTo('https://malicious-site.com');

    process.on('SIGINT', async () => {
        await agent.shutdown();
        process.exit();
    });
}

runDemo().catch(err => console.error('Demo Error:', err));
