const io = require('socket.io-client');
require('dotenv').config();

const SERVER_URL = `http://localhost:${process.env.PORT || 3000}`;
const socket = io(SERVER_URL);

socket.on('connect', () => {
    console.log('Connected to Control Server as Admin/Researcher');

    // Demonstrate Shell Request
    console.log('Requesting WHOAMI command on ANDROID_DEVICE_01...');
    socket.emit('request_shell', {
        deviceId: 'ANDROID_DEVICE_01',
        command: 'whoami'
    });

    // Demonstrate File List Request
    console.log('Requesting file list for /data/local/tmp...');
    socket.emit('request_files', {
        deviceId: 'ANDROID_DEVICE_01',
        path: '/data/local/tmp'
    });
});

socket.on('diagnostic_data', (payload) => {
    console.log(`\n[RESULT] Received ${payload.type} from ${payload.deviceId}:`);
    console.log(JSON.stringify(payload.data || payload.error, null, 2));
});

socket.on('emergency_shutdown', (data) => {
    console.log('\n!!! SERVER BROADCASTED DISCONNECT !!!', data.reason);
    process.exit();
});
