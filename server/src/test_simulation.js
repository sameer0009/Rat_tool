const io = require('socket.io-client');
const API_URL = 'http://localhost:3000';

console.log("Starting Simulation Agent...");

const socket = io(API_URL, {
    query: { deviceId: 'ANDROID_DEVICE_01' }
});

socket.on('connect', () => {
    console.log("Connected to Control Server as ANDROID_DEVICE_01");
});

socket.on('run_task', (task) => {
    console.log(`[AGENT] Received Task: ${task.type} (${task.description})`);

    // Simulate processing
    setTimeout(() => {
        let response = { status: 'success' };

        switch (task.type) {
            case 'PS':
                response.processes = [
                    { name: 'system_server', pid: 156, uid: 1000 },
                    { name: 'com.research.agent', pid: 1502, uid: 10142 }
                ];
                break;
            case 'NET':
                response.connected = true;
                response.interfaces = [{ name: 'wlan0', isUp: true }];
                break;
            case 'SYS':
                response.manufacturer = "Google";
                response.model = "Pixel 6";
                response.sdkInt = 33;
                break;
            case 'SHELL':
                response.data = "uid=10142(u0_a142) gid=10142(u0_a142) groups=10142(u0_a142)";
                break;
        }

        console.log(`[AGENT] Sending data for ${task.type}`);
        socket.emit('diagnostic_data', { type: task.type.toLowerCase(), data: response });
    }, 1000);
});

socket.on('disconnect', () => {
    console.log("Disconnected from server.");
    process.exit(0);
});
