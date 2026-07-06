// ===== CONFIGURACIÓN =====
const API_URL = 'http://localhost:8080/api';

// ===== FUNCIONES DE API =====
async function api(method, endpoint, data = null) {
    const options = {
        method: method,
        headers: { 'Content-Type': 'application/json' }
    };
    
    if (data) {
        const body = JSON.stringify(data);
        console.log('📤 Enviando a ' + endpoint + ':', body);
        options.body = body;
    }
    
    try {
        const response = await fetch(`${API_URL}${endpoint}`, options);
        const text = await response.text();
        console.log('📥 Respuesta de ' + endpoint + ':', text);
        
        if (!response.ok) {
            let errorMsg = text;
            try {
                const json = JSON.parse(text);
                errorMsg = json.message || json.error || text;
            } catch (e) {}
            throw new Error(errorMsg);
        }
        
        // Intentar parsear como JSON, si falla devolver el texto
        try {
            return JSON.parse(text);
        } catch (e) {
            return { mensaje: text, success: true };
        }
    } catch (error) {
        console.error('❌ Error en api:', error);
        throw error;
    }
}

// ===== VARIABLES GLOBALES =====
let productos = [];

// ===== INICIALIZACIÓN =====
document.addEventListener('DOMContentLoaded', async function() {
    console.log('🚀 INICIALIZANDO APLICACIÓN...');
    
    try {
        await cargarCategorias();
        await cargarProductos();
        await cargarPedidos();
        await actualizarCarrito();
        
        console.log('✅ INICIALIZACIÓN COMPLETA');
        document.getElementById('formProducto').addEventListener('submit', guardarProducto);
    } catch (error) {
        console.error('❌ Error en inicialización:', error);
        mostrarNotificacion('Error al iniciar: ' + error.message, 'error');
    }
});

// ===== NAVEGACIÓN =====
function mostrarSeccion(id) {
    document.querySelectorAll('.seccion').forEach(s => s.classList.remove('active'));
    document.getElementById(`seccion-${id}`).classList.add('active');
    document.querySelectorAll('.nav button').forEach(b => b.classList.remove('active'));
    
    document.querySelectorAll('.nav button').forEach(b => {
        if (b.textContent.toLowerCase().includes(id)) b.classList.add('active');
    });
}

// ===== NOTIFICACIONES =====
function mostrarNotificacion(mensaje, tipo = 'info') {
    const n = document.getElementById('notificacion');
    n.className = `notificacion ${tipo} mostrar`;
    n.textContent = mensaje;
    setTimeout(() => n.classList.remove('mostrar'), 4000);
}

// ===== PRODUCTOS =====
async function cargarProductos() {
    try {
        productos = await api('GET', '/productos');
        console.log('📦 Productos cargados:', productos);
        renderizarProductos(productos);
    } catch (error) {
        mostrarNotificacion('Error al cargar productos: ' + error.message, 'error');
    }
}

function renderizarProductos(lista) {
    console.log('📋 Renderizando productos. Lista:', lista);
    
    const container = document.getElementById('listaProductos');
    if (!lista || lista.length === 0) {
        container.innerHTML = '<p style="text-align:center;padding:40px;color:#6c757d;">No hay productos</p>';
        return;
    }
    
    container.innerHTML = lista.map(p => {
        const id = Number(p.id);
        console.log('🔍 Producto ID:', id, 'Nombre:', p.nombre);
        
        return `
        <div class="producto-card">
            <img src="${p.imagenUrl || 'https://via.placeholder.com/300x200/6C63FF/FFFFFF?text=Producto'}" alt="${p.nombre}">
            <div class="info">
                <h3>${p.nombre}</h3>
                <div class="desc">${p.descripcion || ''}</div>
                <div style="display:flex; justify-content:space-between; align-items:center; margin-top:8px;">
                    <span class="precio">$${p.precio.toFixed(2)}</span>
                    <span class="stock ${p.stock < 10 ? 'bajo' : ''}">📦 ${p.stock}</span>
                </div>
                <div class="acciones">
                    <button class="btn btn-primary btn-sm" onclick="editarProducto(${id})">
                        <i class="fas fa-edit"></i>
                    </button>
                    <button class="btn btn-danger btn-sm" onclick="eliminarProducto(${id})">
                        <i class="fas fa-trash"></i>
                    </button>
                    <button class="btn btn-success btn-sm" onclick="agregarAlCarrito(${id})">
                        <i class="fas fa-cart-plus"></i>
                    </button>
                </div>
            </div>
        </div>
    `}).join('');
}

async function buscarProductos() {
    const termino = document.getElementById('buscarProducto').value.trim();
    if (!termino) { 
        await cargarProductos(); 
        return; 
    }
    
    const filtrados = productos.filter(p => 
        p.nombre.toLowerCase().includes(termino.toLowerCase())
    );
    renderizarProductos(filtrados);
}

// ===== MODAL PRODUCTO =====
function mostrarModalProducto(id = 0) {
    const modal = document.getElementById('modalProducto');
    const titulo = document.getElementById('modalTitulo');
    document.getElementById('productoId').value = id;
    
    if (id > 0) {
        titulo.textContent = 'Editar Producto';
        const p = productos.find(prod => prod.id == id);
        if (p) {
            document.getElementById('prodNombre').value = p.nombre;
            document.getElementById('prodDescripcion').value = p.descripcion || '';
            document.getElementById('prodPrecio').value = p.precio;
            document.getElementById('prodStock').value = p.stock;
            document.getElementById('prodImagen').value = p.imagenUrl || '';
            if (p.categoria) document.getElementById('prodCategoria').value = p.categoria.id;
        }
    } else {
        titulo.textContent = 'Agregar Producto';
        document.getElementById('formProducto').reset();
    }
    
    modal.style.display = 'flex';
}

function cerrarModal() {
    document.getElementById('modalProducto').style.display = 'none';
}

async function guardarProducto(e) {
    e.preventDefault();
    
    const id = parseInt(document.getElementById('productoId').value);
    const nombre = document.getElementById('prodNombre').value.trim();
    const descripcion = document.getElementById('prodDescripcion').value.trim();
    const precio = parseFloat(document.getElementById('prodPrecio').value);
    const stock = parseInt(document.getElementById('prodStock').value);
    const imagenUrl = document.getElementById('prodImagen').value.trim();
    const categoriaId = document.getElementById('prodCategoria').value;
    
    if (!nombre || !precio || isNaN(stock)) {
        mostrarNotificacion('Complete todos los campos obligatorios', 'error');
        return;
    }
    
    const producto = { nombre, descripcion, precio, stock, imagenUrl };
    if (categoriaId) producto.categoria = { id: parseInt(categoriaId) };
    
    try {
        if (id > 0) {
            await api('PUT', `/productos/${id}`, producto);
            mostrarNotificacion('Producto actualizado', 'exito');
        } else {
            await api('POST', '/productos', producto);
            mostrarNotificacion('Producto agregado', 'exito');
        }
        cerrarModal();
        await cargarProductos();
        await cargarCategorias();
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

async function editarProducto(id) {
    console.log('✏️ Editar producto con ID:', id);
    mostrarModalProducto(id);
}

async function eliminarProducto(id) {
    console.log('🗑️ Eliminar producto con ID:', id);
    const idNum = Number(id);
    if (isNaN(idNum) || idNum <= 0) {
        mostrarNotificacion('Error: ID inválido', 'error');
        return;
    }
    if (!confirm('¿Eliminar este producto?')) return;
    try {
        await api('DELETE', `/productos/${idNum}`);
        mostrarNotificacion('✅ Producto eliminado', 'exito');
        await cargarProductos();
    } catch (error) {
        console.error('❌ Error:', error);
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

// ===== CATEGORÍAS =====
async function cargarCategorias() {
    try {
        const categorias = await api('GET', '/categorias');
        const select = document.getElementById('prodCategoria');
        const valorActual = select.value;
        select.innerHTML = '<option value="">Sin categoría</option>';
        categorias.forEach(c => {
            const option = document.createElement('option');
            option.value = c.id;
            option.textContent = c.nombre;
            select.appendChild(option);
        });
        if (valorActual) select.value = valorActual;
    } catch (error) {
        console.error('Error cargando categorías:', error);
    }
}

// ===== CARRITO =====
async function agregarAlCarrito(productoId) {
    console.log('🔄 FUNCIÓN agregarAlCarrito LLAMADA');
    console.log('🔄 productoId recibido:', productoId);
    console.log('🔄 Tipo de productoId:', typeof productoId);
    
    if (productoId === undefined || productoId === null || isNaN(productoId) || productoId <= 0) {
        mostrarNotificacion('❌ Error: ID de producto inválido', 'error');
        console.error('❌ ID inválido:', productoId);
        return;
    }
    
    const id = Number(productoId);
    console.log('🔄 ID final:', id);
    
    const cantidad = prompt('¿Cuántas unidades deseas agregar?', '1');
    if (cantidad === null) return;
    
    const cant = parseInt(cantidad);
    if (isNaN(cant) || cant <= 0) {
        mostrarNotificacion('Cantidad inválida', 'error');
        return;
    }
    
    console.log('🔍 Buscando producto con ID:', id);
    console.log('🔍 Productos disponibles:', productos);
    
    let producto = productos.find(p => p.id == id);
    
    if (!producto) {
        console.log('🔍 Intentando búsqueda con toString()...');
        producto = productos.find(p => p.id.toString() === id.toString());
    }
    
    if (!producto) {
        console.log('🔍 Intentando búsqueda manual...');
        for (let i = 0; i < productos.length; i++) {
            const p = productos[i];
            if (p.id == id) {
                producto = p;
                break;
            }
        }
    }
    
    console.log('🔍 Producto encontrado:', producto);
    
    if (!producto) {
        mostrarNotificacion('Producto no encontrado', 'error');
        console.error('❌ Producto no encontrado para ID:', id);
        return;
    }
    
    if (cant > producto.stock) {
        mostrarNotificacion(`Stock insuficiente. Disponible: ${producto.stock}`, 'error');
        return;
    }
    
    const datos = { productoId: id, cantidad: cant };
    console.log('📤 Enviando al servidor:', JSON.stringify(datos));
    
    try {
        const response = await fetch(`${API_URL}/carrito`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(datos)
        });
        
        const text = await response.text();
        console.log('📥 Respuesta del servidor:', text);
        
        if (!response.ok) {
            let errorMsg = text;
            try {
                const json = JSON.parse(text);
                errorMsg = json.error || json.message || text;
            } catch (e) {}
            throw new Error(errorMsg);
        }
        
        mostrarNotificacion(`✅ ${producto.nombre} agregado al carrito`, 'exito');
        await actualizarCarrito();
        
    } catch (error) {
        console.error('❌ Error:', error);
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

async function actualizarCarrito() {
    try {
        const items = await api('GET', '/carrito');
        console.log('🛒 Carrito actual:', items);
        
        const container = document.getElementById('contenidoCarrito');
        const acciones = document.getElementById('carritoAcciones');
        
        const itemsMap = items || {};
        const keys = Object.keys(itemsMap);
        
        if (keys.length === 0) {
            container.innerHTML = '<p style="text-align:center;padding:20px;color:#6c757d;">🛒 Carrito vacío</p>';
            acciones.style.display = 'none';
            return;
        }
        
        let html = '';
        let total = 0;
        
        for (const id of keys) {
            const cantidad = itemsMap[id];
            const p = productos.find(prod => prod.id == id);
            if (!p) continue;
            
            const subtotal = p.precio * cantidad;
            total += subtotal;
            
            html += `
                <div class="carrito-item">
                    <div class="info">
                        <img src="${p.imagenUrl || 'https://via.placeholder.com/50x50/6C63FF/FFFFFF?text=' + p.nombre.charAt(0)}" alt="${p.nombre}">
                        <div>
                            <strong>${p.nombre}</strong>
                            <br>
                            <small>$${p.precio.toFixed(2)} c/u</small>
                        </div>
                    </div>
                    <div>
                        <button class="btn btn-secondary btn-sm" onclick="cambiarCantidadCarrito(${id}, -1)">-</button>
                        <span style="margin:0 10px; font-weight:bold;">${cantidad}</span>
                        <button class="btn btn-secondary btn-sm" onclick="cambiarCantidadCarrito(${id}, 1)">+</button>
                    </div>
                    <span class="precio">$${subtotal.toFixed(2)}</span>
                    <button class="btn btn-danger btn-sm" onclick="eliminarDelCarrito(${id})">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            `;
        }
        
        html += `
            <div style="text-align:right;font-size:1.2rem;font-weight:bold;padding-top:10px;border-top:2px solid #eee;">
                TOTAL: $${total.toFixed(2)}
            </div>
        `;
        
        container.innerHTML = html;
        acciones.style.display = 'block';
        
    } catch (error) {
        console.error('❌ Error actualizando carrito:', error);
        mostrarNotificacion('Error al actualizar carrito: ' + error.message, 'error');
    }
}

async function cambiarCantidadCarrito(productoId, delta) {
    try {
        const items = await api('GET', '/carrito');
        const itemsMap = items || {};
        const cantidadActual = itemsMap[productoId] || 0;
        const nuevaCantidad = cantidadActual + delta;
        
        if (nuevaCantidad <= 0) {
            await api('DELETE', `/carrito/${productoId}`);
        } else {
            await api('DELETE', `/carrito/${productoId}`);
            await api('POST', '/carrito', { productoId, cantidad: nuevaCantidad });
        }
        await actualizarCarrito();
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

async function eliminarDelCarrito(productoId) {
    try {
        await api('DELETE', `/carrito/${productoId}`);
        await actualizarCarrito();
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

// ===== PEDIDOS =====
async function realizarPedido() {
    try {
        const items = await api('GET', '/carrito');
        const itemsMap = items || {};
        
        if (Object.keys(itemsMap).length === 0) {
            mostrarNotificacion('Carrito vacío', 'error');
            return;
        }
        
        if (!confirm('¿Confirmar pedido?')) return;
        
        const lineas = Object.entries(itemsMap).map(([id, cantidad]) => ({
            productoId: parseInt(id),
            cantidad: cantidad
        }));
        
        console.log('📤 Creando pedido:', { lineas });
        await api('POST', '/pedidos', { lineas });
        
        mostrarNotificacion('✅ Pedido realizado exitosamente', 'exito');
        await actualizarCarrito();
        await cargarPedidos();
        mostrarSeccion('pedidos');
        
    } catch (error) {
        console.error('❌ Error al realizar pedido:', error);
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

async function cargarPedidos() {
    try {
        const pedidos = await api('GET', '/pedidos');
        const container = document.getElementById('listaPedidos');
        
        if (!pedidos || pedidos.length === 0) {
            container.innerHTML = '<p style="text-align:center;padding:20px;color:#6c757d;">No hay pedidos</p>';
            return;
        }
        
        container.innerHTML = pedidos.map(p => {
            const total = p.lineas ? p.lineas.reduce((sum, l) => sum + (l.subtotal || 0), 0) : 0;
            return `
                <div class="pedido-card estado-${p.estado}">
                    <div class="pedido-header">
                        <strong>Pedido #${p.id}</strong>
                        <span class="pedido-estado ${p.estado}">${p.estado}</span>
                        <span style="font-size:0.8rem;color:#6c757d;">
                            ${p.fechaCreacion ? new Date(p.fechaCreacion).toLocaleDateString() : ''}
                        </span>
                    </div>
                    <div style="margin:8px 0;">
                        ${p.lineas ? p.lineas.map(l => 
                            `• ${l.cantidad}x ${l.producto ? l.producto.nombre : 'Producto ID:'+l.productoId} 
                             $${(l.subtotal || 0).toFixed(2)}`
                        ).join('<br>') : ''}
                    </div>
                    <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
                        <strong style="color:#6C63FF;">Total: $${total.toFixed(2)}</strong>
                        <div style="display:flex; gap:5px; flex-wrap:wrap;">
                            ${p.estado === 'PENDIENTE' ? `
                                <button class="btn btn-success btn-sm" onclick="cambiarEstadoPedido(${p.id}, 'CONFIRMADO')">
                                    Confirmar
                                </button>
                                <button class="btn btn-danger btn-sm" onclick="cambiarEstadoPedido(${p.id}, 'CANCELADO')">
                                    Cancelar
                                </button>
                            ` : ''}
                            ${p.estado === 'CONFIRMADO' ? `
                                <button class="btn btn-warning btn-sm" onclick="cambiarEstadoPedido(${p.id}, 'ENVIADO')">
                                    Enviar
                                </button>
                            ` : ''}
                            ${p.estado === 'ENVIADO' ? `
                                <button class="btn btn-success btn-sm" onclick="cambiarEstadoPedido(${p.id}, 'ENTREGADO')">
                                    Entregar
                                </button>
                            ` : ''}
                        </div>
                    </div>
                </div>
            `;
        }).join('');
    } catch (error) {
        console.error('❌ Error al cargar pedidos:', error);
        mostrarNotificacion('Error al cargar pedidos: ' + error.message, 'error');
    }
}

async function cambiarEstadoPedido(id, nuevoEstado) {
    try {
        await api('PUT', `/pedidos/${id}/estado`, { estado: nuevoEstado });
        mostrarNotificacion(`Pedido #${id} actualizado a ${nuevoEstado}`, 'exito');
        await cargarPedidos();
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

// ===== ADMINISTRACIÓN =====
async function verStockBajo() {
    try {
        const stats = await api('GET', '/estadisticas');
        const container = document.getElementById('adminResultados');
        
        if (stats && stats.productosBajoStockLista && stats.productosBajoStockLista.length > 0) {
            let html = '<h4>⚠️ Productos con stock bajo:</h4><ul style="list-style:none;padding:0;">';
            stats.productosBajoStockLista.forEach(p => {
                html += `<li style="padding:8px 0;border-bottom:1px solid #eee;">
                    ${p.nombre} - <strong style="color:#dc3545;">Stock: ${p.stock}</strong>
                </li>`;
            });
            html += '</ul>';
            container.innerHTML = html;
        } else {
            container.innerHTML = '<p style="color:#28a745;">✅ Todos los productos tienen stock suficiente</p>';
        }
        container.classList.add('visible');
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}

async function verEstadisticas() {
    try {
        const stats = await api('GET', '/estadisticas');
        const container = document.getElementById('adminResultados');
        container.innerHTML = `
            <div style="display:grid; grid-template-columns:repeat(auto-fit,minmax(150px,1fr)); gap:15px;">
                <div style="text-align:center;padding:15px;background:#f8f9fa;border-radius:8px;">
                    <div style="font-size:2rem;font-weight:bold;color:#6C63FF;">${stats.totalProductos || 0}</div>
                    <div style="color:#6c757d;">Productos</div>
                </div>
                <div style="text-align:center;padding:15px;background:#f8f9fa;border-radius:8px;">
                    <div style="font-size:2rem;font-weight:bold;color:#28a745;">${stats.totalPedidos || 0}</div>
                    <div style="color:#6c757d;">Pedidos</div>
                </div>
                <div style="text-align:center;padding:15px;background:#f8f9fa;border-radius:8px;">
                    <div style="font-size:2rem;font-weight:bold;color:#dc3545;">${stats.productosBajoStock || 0}</div>
                    <div style="color:#6c757d;">Stock Bajo</div>
                </div>
            </div>
        `;
        container.classList.add('visible');
    } catch (error) {
        mostrarNotificacion('Error: ' + error.message, 'error');
    }
}