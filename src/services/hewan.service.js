const { db } = require('../models');

const catalogFields = payload => ({
  nama: payload.nama,
  jenis: payload.jenis,
  tanggal_lahir: payload.tanggal_lahir ?? null,
  harga: payload.harga,
  status: payload.status ?? 'tersedia',
});

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(catalogFields(payload), { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll() {
    return await db.Hewan.findAll({
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      const error = new Error('Hewan tidak ditemukan');
      error.statusCode = 404;
      throw error;
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(catalogFields(payload), { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;