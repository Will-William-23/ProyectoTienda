// Sistema de Facturación Inteligente - Boutique Uniformes
// Archivo: facturacion.js

class FacturacionSystem {
    constructor() {
        this.currentInvoice = {
            customer: null,
            items: [],
            subtotal: 0,
            tax: 0,
            total: 0
        };
        this.editingInvoiceId = null;
        this.currentLanguage = localStorage.getItem('language') || 'es';
        this.currentTheme = localStorage.getItem('theme') || 'light';
        
        this.init();
    }

    init() {
        this.loadTheme();
        this.loadLanguage();
        this.setupEventListeners();
        this.setCurrentDate();
        this.loadInvoiceList();
    }

    setupEventListeners() {
        // Customer search
        const customerSearch = document.getElementById('customerSearch');
        if (customerSearch) {
            customerSearch.addEventListener('input', this.debounce(this.searchCustomer.bind(this), 300));
        }

        // Product search
        const productSearch = document.getElementById('productSearch');
        if (productSearch) {
            productSearch.addEventListener('input', this.debounce(this.searchProduct.bind(this), 300));
        }

        // Buttons
        const addProductBtn = document.getElementById('addProductBtn');
        if (addProductBtn) {
            addProductBtn.addEventListener('click', this.addProductToInvoice.bind(this));
        }

        const saveInvoiceBtn = document.getElementById('saveInvoiceBtn');
        if (saveInvoiceBtn) {
            saveInvoiceBtn.addEventListener('click', this.saveInvoice.bind(this));
        }

        const clearInvoiceBtn = document.getElementById('clearInvoiceBtn');
        if (clearInvoiceBtn) {
            clearInvoiceBtn.addEventListener('click', this.clearInvoice.bind(this));
        }

        // Search invoices
        const searchInvoices = document.getElementById('searchInvoices');
        if (searchInvoices) {
            searchInvoices.addEventListener('input', this.debounce(this.searchInvoices.bind(this), 300));
        }

        // Refresh invoices
        const refreshInvoicesBtn = document.getElementById('refreshInvoicesBtn');
        if (refreshInvoicesBtn) {
            refreshInvoicesBtn.addEventListener('click', this.loadInvoiceList.bind(this));
        }

        // Close search results when clicking outside
        document.addEventListener('click', (e) => {
            if (!e.target.closest('.search-container')) {
                document.querySelectorAll('.search-results').forEach(el => el.classList.add('d-none'));
            }
        });
    }

    async searchCustomer(event) {
        const query = event.target.value.trim();
        const resultsContainer = document.getElementById('customerResults');
        
        if (query.length < 2) {
            resultsContainer.classList.add('d-none');
            return;
        }

        try {
            const response = await fetch(`/ventas/api/buscar-cliente?query=${encodeURIComponent(query)}`);
            const customers = await response.json();
            
            if (customers.length > 0) {
                this.displayCustomerResults(customers);
            } else {
                resultsContainer.innerHTML = '<div class="search-result-item">No se encontraron clientes</div>';
                resultsContainer.classList.remove('d-none');
            }
        } catch (error) {
            console.error('Error searching customers:', error);
            this.showAlert('Error al buscar clientes', 'danger');
        }
    }

    displayCustomerResults(customers) {
        const resultsContainer = document.getElementById('customerResults');
        
        resultsContainer.innerHTML = customers.map(customer => `
            <div class="search-result-item" onclick="facturacion.selectCustomer(${customer.id}, '${customer.nombre}', '${customer.apellido}', '${customer.cedula}', '${customer.telefono}', '${customer.email}')">
                <div class="fw-bold">${customer.nombre} ${customer.apellido}</div>
                <div class="text-muted small">Cédula: ${customer.cedula} | Tel: ${customer.telefono}</div>
            </div>
        `).join('');
        
        resultsContainer.classList.remove('d-none');
    }

    selectCustomer(id, nombre, apellido, cedula, telefono, email) {
        this.currentInvoice.customer = {
            id: id,
            nombre: nombre,
            apellido: apellido,
            cedula: cedula,
            telefono: telefono,
            email: email
        };
        
        // Fill form fields
        document.getElementById('customerSearch').value = `${nombre} ${apellido}`;
        document.getElementById('customerName').value = `${nombre} ${apellido}`;
        document.getElementById('customerPhone').value = telefono;
        document.getElementById('customerEmail').value = email;
        
        // Hide results
        document.getElementById('customerResults').classList.add('d-none');
    }

    async searchProduct(event) {
        const query = event.target.value.trim();
        const resultsContainer = document.getElementById('productResults');
        
        if (query.length < 2) {
            resultsContainer.classList.add('d-none');
            return;
        }

        try {
            const response = await fetch(`/ventas/api/buscar-producto?query=${encodeURIComponent(query)}`);
            const products = await response.json();
            
            if (products.length > 0) {
                this.displayProductResults(products);
            } else {
                resultsContainer.innerHTML = '<div class="search-result-item">No se encontraron productos</div>';
                resultsContainer.classList.remove('d-none');
            }
        } catch (error) {
            console.error('Error searching products:', error);
            this.showAlert('Error al buscar productos', 'danger');
        }
    }

    displayProductResults(products) {
        const resultsContainer = document.getElementById('productResults');
        
        resultsContainer.innerHTML = products.map(product => `
            <div class="search-result-item" onclick="facturacion.selectProduct(${product.id}, '${product.nombre}', '${product.descripcion}', ${product.precio}, ${product.stock})">
                <div class="fw-bold">${product.nombre}</div>
                <div class="text-muted small">
                    ${product.descripcion} | Precio: $${product.precio} | Stock: ${product.stock}
                </div>
            </div>
        `).join('');
        
        resultsContainer.classList.remove('d-none');
    }

    selectProduct(id, nombre, descripcion, precio, stock) {
        const quantity = parseInt(document.getElementById('productQuantity').value) || 1;
        
        if (quantity > stock) {
            this.showAlert(`Stock insuficiente. Disponible: ${stock}`, 'warning');
            return;
        }
        
        // Check if product already exists in invoice
        const existingItem = this.currentInvoice.items.find(item => item.id === id);
        
        if (existingItem) {
            if (existingItem.quantity + quantity > stock) {
                this.showAlert(`Stock insuficiente. Disponible: ${stock}`, 'warning');
                return;
            }
            existingItem.quantity += quantity;
            existingItem.subtotal = existingItem.quantity * existingItem.price;
        } else {
            this.currentInvoice.items.push({
                id: id,
                nombre: nombre,
                descripcion: descripcion,
                price: precio,
                quantity: quantity,
                subtotal: precio * quantity
            });
        }
        
        // Clear product search
        document.getElementById('productSearch').value = '';
        document.getElementById('productQuantity').value = 1;
        document.getElementById('productResults').classList.add('d-none');
        
        // Update invoice display
        this.updateInvoiceDisplay();
    }

    addProductToInvoice() {
        const productSearch = document.getElementById('productSearch').value.trim();
        
        if (!productSearch) {
            this.showAlert('Por favor, busque y seleccione un producto', 'warning');
            return;
        }
        
        // The product should already be selected through the search
        this.showAlert('Producto agregado correctamente', 'success');
    }

    updateInvoiceDisplay() {
        const container = document.getElementById('invoiceItems');
        
        if (this.currentInvoice.items.length === 0) {
            container.innerHTML = `
                <div class="text-center py-5 text-muted">
                    <i class="fas fa-shopping-cart fa-3x mb-3"></i>
                    <p>No hay productos agregados</p>
                </div>
            `;
        } else {
            container.innerHTML = this.currentInvoice.items.map((item, index) => `
                <div class="product-row">
                    <div class="row align-items-center">
                        <div class="col-md-4">
                            <div class="fw-bold">${item.nombre}</div>
                            <div class="text-muted small">${item.descripcion}</div>
                        </div>
                        <div class="col-md-2 text-center">
                            <span class="badge bg-primary">$${item.price.toFixed(2)}</span>
                        </div>
                        <div class="col-md-2 text-center">
                            <input type="number" class="form-control text-center" 
                                   value="${item.quantity}" min="1" 
                                   onchange="facturacion.updateItemQuantity(${index}, this.value)">
                        </div>
                        <div class="col-md-2 text-center">
                            <span class="fw-bold">$${item.subtotal.toFixed(2)}</span>
                        </div>
                        <div class="col-md-2 text-center">
                            <button class="btn btn-danger btn-sm" onclick="facturacion.removeItem(${index})">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </div>
                </div>
            `).join('');
        }
        
        this.updateTotals();
    }

    updateItemQuantity(index, newQuantity) {
        const quantity = parseInt(newQuantity) || 1;
        const item = this.currentInvoice.items[index];
        
        item.quantity = quantity;
        item.subtotal = item.price * quantity;
        
        this.updateInvoiceDisplay();
    }

    removeItem(index) {
        this.currentInvoice.items.splice(index, 1);
        this.updateInvoiceDisplay();
    }

    updateTotals() {
        const subtotal = this.currentInvoice.items.reduce((sum, item) => sum + item.subtotal, 0);
        const tax = subtotal * 0.12; // 12% IVA
        const total = subtotal + tax;
        
        this.currentInvoice.subtotal = subtotal;
        this.currentInvoice.tax = tax;
        this.currentInvoice.total = total;
        
        // Update display
        document.getElementById('subtotalAmount').textContent = `$${subtotal.toFixed(2)}`;
        document.getElementById('taxAmount').textContent = `$${tax.toFixed(2)}`;
        document.getElementById('totalAmount').textContent = `$${total.toFixed(2)}`;
    }

    async saveInvoice() {
        // Validate invoice
        if (!this.currentInvoice.customer) {
            this.showAlert('Por favor, seleccione un cliente', 'warning');
            return;
        }
        
        if (this.currentInvoice.items.length === 0) {
            this.showAlert('Por favor, agregue al menos un producto', 'warning');
            return;
        }
        
        this.showLoading(true);
        
        try {
            // Prepare invoice data
            const invoiceData = {
                cliente: this.currentInvoice.customer,
                fechaVenta: document.getElementById('invoiceDate').value,
                detalles: this.currentInvoice.items.map(item => ({
                    uniforme: { id: item.id },
                    cantidad: item.quantity,
                    precioUnitario: item.price,
                    subtotal: item.subtotal
                })),
                subtotal: this.currentInvoice.subtotal,
                impuesto: this.currentInvoice.tax,
                total: this.currentInvoice.total
            };
            
            const url = this.editingInvoiceId ? `/ventas/api/ventas/${this.editingInvoiceId}` : '/ventas/api/ventas/guardar';
            const method = this.editingInvoiceId ? 'PUT' : 'POST';
            
            const response = await fetch(url, {
                method: method,
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(invoiceData)
            });
            
            const result = await response.json();
            
            if (result.success) {
                this.showAlert(result.message, 'success');
                this.clearInvoice();
                this.loadInvoiceList();
                
                // Switch to invoice list tab
                document.getElementById('invoice-list-tab').click();
            } else {
                this.showAlert(result.message, 'danger');
            }
        } catch (error) {
            console.error('Error saving invoice:', error);
            this.showAlert('Error al guardar la factura', 'danger');
        } finally {
            this.showLoading(false);
        }
    }

    clearInvoice() {
        this.currentInvoice = {
            customer: null,
            items: [],
            subtotal: 0,
            tax: 0,
            total: 0
        };
        
        this.editingInvoiceId = null;
        
        // Clear form
        document.getElementById('customerSearch').value = '';
        document.getElementById('customerName').value = '';
        document.getElementById('customerPhone').value = '';
        document.getElementById('customerEmail').value = '';
        document.getElementById('productSearch').value = '';
        document.getElementById('productQuantity').value = 1;
        document.getElementById('invoiceDate').value = new Date().toISOString().split('T')[0];
        document.getElementById('invoiceNumber').textContent = 'AUTO-GENERATED';
        
        // Update display
        this.updateInvoiceDisplay();
    }

    async loadInvoiceList() {
        try {
            const response = await fetch('/ventas/api/ventas?page=0&size=20');
            const result = await response.json();
            
            if (result.success) {
                this.displayInvoiceList(result.ventas);
            } else {
                this.showAlert(result.message, 'danger');
            }
        } catch (error) {
            console.error('Error loading invoices:', error);
            this.showAlert('Error al cargar las facturas', 'danger');
        }
    }

    displayInvoiceList(invoices) {
        const tbody = document.getElementById('invoiceTableBody');
        
        if (invoices.length === 0) {
            tbody.innerHTML = `
                <tr>
                    <td colspan="6" class="text-center py-4">
                        <i class="fas fa-inbox fa-3x mb-3 text-muted"></i>
                        <p class="text-muted">No hay facturas registradas</p>
                    </td>
                </tr>
            `;
            return;
        }
        
        tbody.innerHTML = invoices.map(invoice => `
            <tr>
                <td>${invoice.numeroFactura}</td>
                <td>${invoice.cliente.nombre} ${invoice.cliente.apellido}</td>
                <td>${this.formatDate(invoice.fechaVenta)}</td>
                <td>$${invoice.total.toFixed(2)}</td>
                <td>
                    <span class="badge ${this.getStatusClass(invoice.estado)}">
                        ${invoice.estado}
                    </span>
                </td>
                <td>
                    <div class="btn-group" role="group">
                        <button class="btn btn-sm btn-outline-primary" onclick="facturacion.viewInvoice(${invoice.id})" title="Ver">
                            <i class="fas fa-eye"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-warning" onclick="facturacion.editInvoice(${invoice.id})" title="Editar">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-danger" onclick="facturacion.deleteInvoice(${invoice.id})" title="Eliminar">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `).join('');
    }

    getStatusClass(status) {
        switch(status) {
            case 'COMPLETADA': return 'badge-success';
            case 'PENDIENTE': return 'badge-warning';
            case 'CANCELADA': return 'badge-danger';
            default: return 'badge-secondary';
        }
    }

    formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('es-ES');
    }

    async viewInvoice(id) {
        try {
            const response = await fetch(`/ventas/api/ventas/${id}`);
            const result = await response.json();
            
            if (result.success) {
                window.open(`/ventas/ver/${id}`, '_blank');
            } else {
                this.showAlert(result.message, 'danger');
            }
        } catch (error) {
            console.error('Error viewing invoice:', error);
            this.showAlert('Error al ver la factura', 'danger');
        }
    }

    async editInvoice(id) {
        try {
            const response = await fetch(`/ventas/api/ventas/${id}`);
            const result = await response.json();
            
            if (result.success) {
                const venta = result.venta;
                
                // Load invoice data for editing
                this.editingInvoiceId = id;
                
                // Fill customer data
                this.selectCustomer(
                    venta.cliente.id,
                    venta.cliente.nombre,
                    venta.cliente.apellido,
                    venta.cliente.cedula,
                    venta.cliente.telefono,
                    venta.cliente.email
                );
                
                // Fill items
                this.currentInvoice.items = venta.detalles.map(detalle => ({
                    id: detalle.uniforme.id,
                    nombre: detalle.uniforme.nombre,
                    descripcion: detalle.uniforme.descripcion,
                    price: detalle.precioUnitario,
                    quantity: detalle.cantidad,
                    subtotal: detalle.subtotal
                }));
                
                // Update display
                this.updateInvoiceDisplay();
                
                // Switch to new invoice tab
                document.getElementById('new-invoice-tab').click();
                
                this.showAlert('Factura cargada para edición', 'success');
            } else {
                this.showAlert(result.message, 'danger');
            }
        } catch (error) {
            console.error('Error editing invoice:', error);
            this.showAlert('Error al cargar la factura', 'danger');
        }
    }

    async deleteInvoice(id) {
        if (!confirm('¿Está seguro de que desea eliminar esta factura?')) {
            return;
        }
        
        try {
            const response = await fetch(`/ventas/api/ventas/${id}`, {
                method: 'DELETE'
            });
            
            const result = await response.json();
            
            if (result.success) {
                this.showAlert(result.message, 'success');
                this.loadInvoiceList();
            } else {
                this.showAlert(result.message, 'danger');
            }
        } catch (error) {
            console.error('Error deleting invoice:', error);
            this.showAlert('Error al eliminar la factura', 'danger');
        }
    }

    searchInvoices(event) {
        const query = event.target.value.toLowerCase();
        const rows = document.querySelectorAll('#invoiceTableBody tr');
        
        rows.forEach(row => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(query) ? '' : 'none';
        });
    }

    setCurrentDate() {
        const today = new Date().toISOString().split('T')[0];
        const dateInput = document.getElementById('invoiceDate');
        if (dateInput) {
            dateInput.value = today;
        }
    }

    loadTheme() {
        document.body.setAttribute('data-theme', this.currentTheme);
        this.updateThemeButton();
    }

    updateThemeButton() {
        const themeIcon = document.getElementById('themeIcon');
        const themeText = document.getElementById('themeText');
        
        if (themeIcon && themeText) {
            if (this.currentTheme === 'dark') {
                themeIcon.className = 'fas fa-sun';
                themeText.textContent = this.currentLanguage === 'es' ? 'Tema Claro' : 'Light Theme';
            } else {
                themeIcon.className = 'fas fa-moon';
                themeText.textContent = this.currentLanguage === 'es' ? 'Tema Oscuro' : 'Dark Theme';
            }
        }
    }

    loadLanguage() {
        this.changeLanguage();
        this.updateLanguageButton();
    }

    changeLanguage() {
        const elements = document.querySelectorAll('[data-lang-es][data-lang-en]');
        
        elements.forEach(element => {
            const text = element.getAttribute(`data-lang-${this.currentLanguage}`);
            if (text) {
                if (element.placeholder !== undefined) {
                    element.placeholder = text;
                } else {
                    element.textContent = text;
                }
            }
        });
    }

    updateLanguageButton() {
        const langIcon = document.getElementById('langIcon');
        const langText = document.getElementById('langText');
        
        if (langIcon && langText) {
            if (this.currentLanguage === 'en') {
                langIcon.className = 'fas fa-flag-usa';
                langText.textContent = 'English';
            } else {
                langIcon.className = 'fas fa-flag';
                langText.textContent = 'Español';
            }
        }
    }

    showLoading(show) {
        const spinner = document.getElementById('loadingSpinner');
        if (spinner) {
            spinner.style.display = show ? 'block' : 'none';
        }
    }

    showAlert(message, type) {
        // Remove existing alerts
        const existingAlerts = document.querySelectorAll('.alert');
        existingAlerts.forEach(alert => alert.remove());
        
        // Create new alert
        const alert = document.createElement('div');
        alert.className = `alert alert-${type} alert-dismissible fade show`;
        alert.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        
        // Insert at the top of main container
        const mainContainer = document.querySelector('.main-container');
        if (mainContainer) {
            mainContainer.insertBefore(alert, mainContainer.firstChild);
            
            // Auto-dismiss after 5 seconds
            setTimeout(() => {
                if (alert.parentNode) {
                    alert.remove();
                }
            }, 5000);
        }
    }

    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }
}

// Global functions for theme and language
function toggleTheme() {
    if (window.facturacion) {
        window.facturacion.currentTheme = window.facturacion.currentTheme === 'light' ? 'dark' : 'light';
        localStorage.setItem('theme', window.facturacion.currentTheme);
        window.facturacion.loadTheme();
    }
}

function toggleLanguage() {
    if (window.facturacion) {
        window.facturacion.currentLanguage = window.facturacion.currentLanguage === 'es' ? 'en' : 'es';
        localStorage.setItem('language', window.facturacion.currentLanguage);
        window.facturacion.loadLanguage();
    }
}

// Initialize the system when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    window.facturacion = new FacturacionSystem();
});
