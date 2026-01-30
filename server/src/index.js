const express = require('express');
const http = require('http');
const { Server } = require('socket.io');
const jwt = require('jsonwebtoken');
const cors = require('cors');
const fs = require('fs');
const path = require('path');
require('dotenv').config();

const app = express();
const server = http.createServer(app);
const io = new Server(server, {
  cors: {
    origin: "*",
    methods: ["GET", "POST"]
  }
});

app.use(cors());
app.use(express.json());
app.use(express.static('public'));

const PORT = process.env.PORT || 3000;
const JWT_SECRET = process.env.JWT_SECRET;

// In-memory store for connected agents (replace with DB for production)
const connectedAgents = new Map();
const AUDIT_LOG_FILE = path.join(__dirname, '../audit.log');

function persistentAuditLog(msg) {
  const timestamp = new Date().toISOString();
  const logEntry = `[${timestamp}] ${msg}\n`;
  fs.appendFileSync(AUDIT_LOG_FILE, logEntry);
  console.log(msg);
}

// Authentication Middleware for Researchers (Web Dashboard)
const authenticateResearcher = (req, res, next) => {
  const token = req.headers['authorization']?.split(' ')[1];
  if (!token) return res.status(401).json({ error: 'Unauthorized' });

  jwt.verify(token, JWT_SECRET, (err, decoded) => {
    if (err) return res.status(403).json({ error: 'Invalid token' });
    req.user = decoded;
    next();
  });
};

// --- REST API Endpoints ---

app.get('/health', (req, res) => {
  res.json({ status: 'active', timestamp: new Date().toISOString() });
});

// Broadcast Global Kill-Switch
app.post('/api/admin/kill-switch', (req, res) => {
  const apiKey = req.headers['x-api-key'];
  if (apiKey !== process.env.ADMIN_API_KEY) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  console.log('!!! GLOBAL KILL-SWITCH TRIGGERED !!!');
  io.emit('emergency_shutdown', { reason: 'Admin Kill-Switch Triggered' });
  res.json({ message: 'Global kill-switch broadcasted successfully' });
});

// --- WebSocket Logic for Agent Communication ---

io.use((socket, next) => {
  const deviceId = socket.handshake.query.deviceId;
  const token = socket.handshake.auth.token;

  if (!deviceId) return next(new Error('deviceId required'));

  // For dev, we'll allow connection, but in production, verify device binding token
  socket.deviceId = deviceId;
  next();
});

io.on('connection', (socket) => {
  console.log(`Agent Connected: ${socket.deviceId} (Socket ID: ${socket.id})`);
  connectedAgents.set(socket.deviceId, socket.id);

  socket.on('disconnect', () => {
    console.log(`Agent Disconnected: ${socket.deviceId}`);
    connectedAgents.delete(socket.deviceId);
  });

  // Handle Diagnostic Updates (Streaming from agent)
  socket.on('diagnostic_data', (payload) => {
    // payload should be encrypted; audit log the metadata
    console.log(`[AUDIT] Data received from ${socket.deviceId}: ${payload.type}`);
    // Relay to connected researcher dashboard if active
    io.emit(`stream_${socket.deviceId}`, payload);
  });

  // Handle Consent Status Updates
  socket.on('consent_update', (status) => {
    console.log(`[AUDIT] ${socket.deviceId} consent status: ${status.state}`);
  });

  // --- Advanced RAT Task Dispatchers ---

  socket.on('request_shell', (data) => {
    console.log(`[TASK] Researcher requesting shell on ${socket.deviceId}: ${data.command}`);
    // Check if device is connected and relay
    socket.emit('run_task', { type: 'SHELL', command: data.command, description: `Execute: ${data.command}` });
  });

  socket.on('request_files', (data) => {
    console.log(`[TASK] Researcher listing files on ${socket.deviceId} at ${data.path}`);
    socket.emit('run_task', { type: 'LS', path: data.path, description: `List directory: ${data.path}` });
  });

  socket.on('request_ps', (data) => {
    console.log(`[TASK] Researcher requesting process list on ${socket.deviceId}`);
    socket.emit('run_task', { type: 'PS', description: 'Enumerate running processes' });
  });

  socket.on('request_capture', (data) => {
    console.log(`[TASK] Researcher requesting screen capture on ${socket.deviceId}`);
    socket.emit('run_task', { type: 'SCREENSHOT', description: 'Capture screen for visual evidence' });
  });

  socket.on('request_net', (data) => {
    persistentAuditLog(`[TASK] Network audit requested for ${socket.deviceId}`);
    socket.emit('run_task', { type: 'NET', description: 'Enumerate network interfaces and state' });
  });

  socket.on('request_sys', (data) => {
    persistentAuditLog(`[TASK] System environment audit requested for ${socket.deviceId}`);
    socket.emit('run_task', { type: 'SYS', description: 'Collect hardware and firmware metadata' });
  });
});

server.listen(PORT, () => {
  console.log(`Control Server running on port ${PORT}`);
});
