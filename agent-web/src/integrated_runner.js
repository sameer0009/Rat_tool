const WebTestingAgent = require('./index');
const io = require('socket.io-client');
require('dotenv').config({ path: '../../server/.env' });

const SERVER_URL = `http://localhost:${process.env.PORT || 3000}`;
const DEVICE_ID = 'WEB_AGENT_01';

async function startIntegratedAgent() {
    const authorizedScope = ['example.com', 'localhost'];
    const agent = new WebTestingAgent(authorizedScope);
    await agent.initialize();

    const socket = io(SERVER_URL, {
        query: { deviceId: DEVICE_ID },
        auth: { token: 'dev_token' }
    });

    socket.on('connect', () => {
        console.log(`[AGENT] Connected to Control Server at ${SERVER_URL}`);
    });

    // Handle Remote Diagnostic Tasks
    socket.on('run_task', async (task) => {
        console.log(`[TASK] Received remote request: ${task.type} for ${task.url}`);

        // Web Agent specific: requires whitelisting and session logging
        const result = await agent.navigateTo(task.url);
        if (result.success) {
            const diag = await agent.collectDiagnostics();
            socket.emit('diagnostic_data', { type: 'web_snapshot', deviceId: DEVICE_ID, data: diag });
        } else {
            socket.emit('diagnostic_data', { type: 'error', deviceId: DEVICE_ID, error: result.error });
        }
    });

    // CRITICAL: Global Kill-Switch Listener
    socket.on('emergency_shutdown', async (data) => {
        console.error(`[KILL-SWITCH] SHUTDOWN SIGNAL RECEIVED: ${data.reason}`);
        await agent.shutdown();
        socket.disconnect();
        console.error('[KILL-SWITCH] Agent terminated and disconnected.');
        process.exit(1);
    });

    socket.on('disconnect', () => {
        console.log('[AGENT] Disconnected from server.');
    });
}

startIntegratedAgent().catch(err => console.error('Agent Launch Error:', err));
