const express = require('express');
const cors = require('cors');
const mysql = require('mysql2/promise');

const app = express();
app.use(cors());
app.use(express.json());

// Conexión a MySQL en XAMPP
const pool = mysql.createPool({
  host: 'localhost',
  user: 'root',
  password: '',
  database: 'cotizaciones_db',
  port: 3306,
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0
});

(async () => {
  try {
    const conn = await pool.getConnection();
    console.log('Conectado a MySQL (XAMPP) -> cotizaciones_db');
    conn.release();
  } catch (err) {
    console.error('Error conectando a MySQL:', err.message);
  }
})();

// Ruta 1: Auto-registrar si no existe, guardar login en historial y permitir acceso
app.post('/api/login', async (req, res) => {
  const { tenantId, correo, clave } = req.body;
  console.log('Petición de Login recibida:', req.body);

  if (!correo || !clave) {
    return res.status(401).json({
      success: false,
      mensaje: 'Falta correo o contraseña'
    });
  }

  const correoLimpio = correo.trim();
  const claveLimpia = clave.trim();
  const nombreIngresado = (tenantId && tenantId.trim() !== '') ? tenantId.trim() : correoLimpio;
  const tenantLimpio = 'empresa';

  try {
    // 1. Buscar si el correo ya existe en usuarios
    const [existingRows] = await pool.query(
      `SELECT id, correo, clave, nombre_usuario
       FROM usuarios
       WHERE correo = ?
       LIMIT 1`,
      [correoLimpio]
    );

    let usuarioId;
    let nombreFinal = nombreIngresado;

    if (existingRows.length === 0) {
      // 2. Si no existe, guardarlo automáticamente en la tabla usuarios
      const [insertResult] = await pool.query(
        `INSERT INTO usuarios (tenant_id, correo, clave, nombre_usuario)
         VALUES (?, ?, ?, ?)`,
        [tenantLimpio, correoLimpio, claveLimpia, nombreIngresado]
      );
      usuarioId = insertResult.insertId;
      console.log(`Nuevo usuario guardado automáticamente en BD: ${correoLimpio}`);
    } else {
      const usuarioExistente = existingRows[0];
      usuarioId = usuarioExistente.id;
      nombreFinal = (tenantId && tenantId.trim() !== '')
        ? tenantId.trim()
        : usuarioExistente.nombre_usuario;

      // Opcional: si cambió la clave o el nombre, lo actualizamos
      await pool.query(
        `UPDATE usuarios
         SET clave = ?, nombre_usuario = ?
         WHERE id = ?`,
        [claveLimpia, nombreFinal, usuarioId]
      );
    }

    // 3. Registrar el inicio de sesión en historial_logins
    await pool.query(
      `INSERT INTO historial_logins (usuario_id, correo, nombre_usuario)
       VALUES (?, ?, ?)`,
      [usuarioId, correoLimpio, nombreFinal]
    );

    return res.json({
      success: true,
      mensaje: 'Bienvenido al sistema',
      nombreUsuario: nombreFinal,
      token: `token-empleado-${usuarioId}`
    });
  } catch (error) {
    console.error('Error en POST /api/login:', error);
    return res.status(500).json({
      success: false,
      mensaje: 'Error interno al guardar o validar el usuario'
    });
  }
});

// Ruta 2: Guardar producto / cotización en MySQL (POST /api/cotizaciones)
app.post('/api/cotizaciones', async (req, res) => {
  console.log('Cotización / producto recibido:', req.body);

  try {
    const items = req.body.items;

    if (!Array.isArray(items) || items.length === 0) {
      return res.status(400).json({
        success: false,
        mensaje: 'No se enviaron ítems para guardar'
      });
    }

    const values = items.map((item) => [
      item.descripcion ?? 'Producto sin nombre',
      Number(item.precio) || 0,
      Number(item.cantidad) || 1,
      item.NombreCliente ?? item.nombreCliente ?? 'Cliente General'
    ]);

    await pool.query(
      `INSERT INTO cotizacion_items (descripcion, precio, cantidad, NombreCliente)
       VALUES ?`,
      [values]
    );

    return res.json({
      success: true,
      mensaje: 'Producto guardado correctamente en la base de datos'
    });
  } catch (error) {
    console.error('Error en POST /api/cotizaciones:', error);
    return res.status(500).json({
      success: false,
      mensaje: 'Error al guardar producto en MySQL'
    });
  }
});

// Ruta 3: Consultar productos / cotizaciones desde MySQL (GET /api/cotizaciones)
app.get('/api/cotizaciones', async (req, res) => {
  console.log('Consultando productos en MySQL...');

  try {
    const [rows] = await pool.query(`
      SELECT descripcion, precio, cantidad, NombreCliente
      FROM cotizacion_items
      ORDER BY id ASC
    `);

    return res.json(rows);
  } catch (error) {
    console.error('Error en GET /api/cotizaciones:', error);
    return res.status(500).json({
      success: false,
      mensaje: 'Error al consultar productos en MySQL'
    });
  }
});

const PORT = 3000;
app.listen(PORT, () => {
  console.log(`API lista y corriendo en http://localhost:${PORT}`);
});