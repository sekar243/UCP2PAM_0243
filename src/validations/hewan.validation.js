const { body } = require('express-validator');

exports.createHewan = [
  body('nama').trim().escape().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().escape().notEmpty(),
  body('harga').isNumeric().withMessage('Harga harus berupa angka').custom(val => val > 0),
  body('tanggal_lahir')
    .optional({ values: 'null' })
    .isDate({ format: 'YYYY-MM-DD' }).withMessage('Format tanggal salah (YYYY-MM-DD)')
    .bail()
    .custom((value) => {
      const hariIni = new Date().toLocaleDateString('sv-SE');
      if (value > hariIni) {
        throw new Error('Tanggal lahir tidak boleh melebihi hari ini');
      }
      return true;
    }),
  body('status').optional().isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];