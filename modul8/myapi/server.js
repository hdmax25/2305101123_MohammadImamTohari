const express = require('express');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;
const DATA_FILE = path.join(__dirname, 'data.json');

// Middleware untuk parsing JSON body
app.use(express.json());

// Helper: membaca data antrean servis dari file data.json (penyimpanan permanen)
function readData() {
    try {
        if (!fs.existsSync(DATA_FILE)) {
            fs.writeFileSync(DATA_FILE, '[]', 'utf8');
            return [];
        }
        const raw = fs.readFileSync(DATA_FILE, 'utf8').trim();
        if (!raw) return [];
        const parsed = JSON.parse(raw);
        return Array.isArray(parsed) ? parsed : [];
    } catch (err) {
        console.error('Gagal membaca data.json:', err.message);
        return [];
    }
}

// Helper: menyimpan data antrean servis ke file data.json
function writeData(data) {
    fs.writeFileSync(DATA_FILE, JSON.stringify(data, null, 2), 'utf8');
}

// Helper: validasi field wajib object servis { namaPelanggan, perangkat, keluhan, statusServis }
function validateServisPayload(body) {
    if (!body || typeof body !== 'object') {
        return 'Body JSON tidak valid';
    }
    const { namaPelanggan, perangkat, keluhan, statusServis } = body;

    if (typeof namaPelanggan !== 'string' || namaPelanggan.trim() === '') {
        return 'Field namaPelanggan wajib diisi';
    }
    if (typeof perangkat !== 'string' || perangkat.trim() === '') {
        return 'Field perangkat wajib diisi';
    }
    if (typeof keluhan !== 'string' || keluhan.trim() === '') {
        return 'Field keluhan wajib diisi';
    }
    if (typeof statusServis !== 'string' || statusServis.trim() === '') {
        return 'Field statusServis wajib diisi';
    }
    return null;
}

// GET /api/data - Ambil semua data antrean servis gadget/laptop
app.get('/api/data', (req, res) => {
    const data = readData();
    res.json({
        message: 'Data antrean servis berhasil diambil',
        data: data
    });
});

// POST /api/data - Tambah antrean servis baru
app.post('/api/data', (req, res) => {
    const errorMsg = validateServisPayload(req.body);
    if (errorMsg) {
        return res.status(400).json({
            message: errorMsg,
            data: null
        });
    }

    const data = readData();
    const maxId = data.reduce((max, item) => (item.id > max ? item.id : max), 0);
    const newItem = {
        id: maxId + 1,
        namaPelanggan: req.body.namaPelanggan.trim(),
        perangkat: req.body.perangkat.trim(),
        keluhan: req.body.keluhan.trim(),
        statusServis: req.body.statusServis.trim()
    };

    data.push(newItem);
    writeData(data);

    res.status(201).json({
        message: `Antrean servis "${newItem.perangkat}" (${newItem.namaPelanggan}) berhasil ditambahkan`,
        data: data
    });
});

// PUT /api/data/:id - Update data antrean servis berdasarkan id
app.put('/api/data/:id', (req, res) => {
    const id = Number(req.params.id);
    const data = readData();
    const index = data.findIndex((item) => item.id === id);

    if (index === -1) {
        return res.status(404).json({
            message: `Data servis dengan ID ${req.params.id} tidak ditemukan`,
            data: null
        });
    }

    const errorMsg = validateServisPayload(req.body);
    if (errorMsg) {
        return res.status(400).json({
            message: errorMsg,
            data: null
        });
    }

    data[index] = {
        id: id,
        namaPelanggan: req.body.namaPelanggan.trim(),
        perangkat: req.body.perangkat.trim(),
        keluhan: req.body.keluhan.trim(),
        statusServis: req.body.statusServis.trim()
    };

    writeData(data);

    res.json({
        message: `Data servis "${data[index].perangkat}" berhasil diperbarui`,
        data: data
    });
});

// DELETE /api/data/:id - Hapus data antrean servis berdasarkan id
app.delete('/api/data/:id', (req, res) => {
    const id = Number(req.params.id);
    const data = readData();
    const index = data.findIndex((item) => item.id === id);

    if (index === -1) {
        return res.status(404).json({
            message: `Data servis dengan ID ${req.params.id} tidak ditemukan`,
            data: null
        });
    }

    const removed = data.splice(index, 1)[0];
    writeData(data);

    res.json({
        message: `Antrean servis "${removed.perangkat}" berhasil dihapus`,
        data: data
    });
});

app.listen(PORT, () => {
    console.log(`Server running at http://localhost:${PORT}`);
});
