const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const authMiddleware = require('../../middlewares/auth.middleware');

router.use(authMiddleware);

router.get('/', hewanController.getMany);
const validation = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');

router.get('/:id', validation.hewanId, validate, hewanController.getOne);
router.post('/', validation.createHewan, validate, hewanController.create);
router.put('/:id', validation.hewanId, validation.createHewan, validate, hewanController.update);
router.delete('/:id', validation.hewanId, validate, hewanController.remove);

module.exports = router;