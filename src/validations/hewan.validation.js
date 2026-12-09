const { body, param } = require('express-validator');

exports.hewanId = [
  param('id').isInt({ min: 1, max: 2147483647 }).withMessage('ID ternak tidak valid'),
];

exports.createHewan = [
  body('nama').isString().bail().trim().isLength({ min: 1, max: 255 })
    .withMessage('Nama hewan wajib diisi, maksimal 255 karakter'),
  body('jenis').isString().bail().trim().isLength({ min: 1, max: 255 })
    .withMessage('Jenis hewan wajib diisi, maksimal 255 karakter'),
  body('harga').isInt({ min: 1, max: 2147483647 })
    .withMessage('Harga harus bilangan bulat 1 sampai 2147483647'),
  body('tanggal_lahir').optional({ nullable: true })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual'),
];