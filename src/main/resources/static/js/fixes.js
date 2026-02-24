// FUNCIONES MEJORADAS PARA LOS BOTONES DE IDIOMA Y TEMA

// Reemplaza la función de dropdown de idioma
function toggleLanguageDropdown() {
    const btn = document.getElementById('btnLang');
    const dropdown = document.getElementById('languageDropdown');
    const userDropdown = document.getElementById('userDropdown');
    
    // Cerrar menú de usuario si está abierto
    userDropdown.classList.remove('show');
    
    // Forzar visibilidad del dropdown
    dropdown.style.zIndex = '10001';
    dropdown.style.visibility = 'visible';
    dropdown.style.display = dropdown.classList.contains('show') ? 'none' : 'block';
    
    // Toggle dropdown y animación del chevron
    dropdown.classList.toggle('show');
    btn.classList.toggle('active');
    
    console.log('Toggle idioma:', dropdown.classList.contains('show'));
}

// Reemplaza la función de dropdown de usuario
function toggleUserDropdown() {
    const btn = document.getElementById('btnUser');
    const dropdown = document.getElementById('userDropdown');
    const languageDropdown = document.getElementById('languageDropdown');
    const languageBtn = document.getElementById('btnLang');
    
    // Cerrar menú de idioma si está abierto
    languageDropdown.classList.remove('show');
    languageBtn.classList.remove('active');
    
    // Forzar visibilidad del dropdown
    dropdown.style.zIndex = '10001';
    dropdown.style.visibility = 'visible';
    dropdown.style.display = dropdown.classList.contains('show') ? 'none' : 'block';
    
    // Toggle dropdown
    dropdown.classList.toggle('show');
    
    console.log('Toggle usuario:', dropdown.classList.contains('show'));
}

// Reemplaza la función de cambio de tema
function toggleTheme() {
    const body = document.body;
    const currentTheme = body.getAttribute('data-theme');
    const newTheme = currentTheme === 'light' ? 'dark' : 'light';
    
    // Aplicar tema
    body.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);
    
    // Forzar cambio de fondo para que sea notorio
    if (newTheme === 'dark') {
        body.style.background = '#181828';
        document.querySelectorAll('.sidebar, .top-bar, .stat-card, .activity-card, .action-btn').forEach(el => {
            el.style.background = 'rgba(24, 24, 40, 0.6)';
            el.style.borderColor = 'rgba(255, 255, 255, 0.1)';
        });
    } else {
        body.style.background = 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)';
        document.querySelectorAll('.sidebar, .top-bar, .stat-card, .activity-card, .action-btn').forEach(el => {
            el.style.background = 'rgba(255, 255, 255, 0.15)';
            el.style.borderColor = 'rgba(255, 255, 255, 0.2)';
        });
    }
    
    // Show notification
    showNotification(
        newTheme === 'dark' ? 
        (getCurrentLanguage() === 'es' ? 'Modo oscuro activado' : 'Dark mode activated') :
        (getCurrentLanguage() === 'es' ? 'Modo claro activado' : 'Light mode activated'),
        'success'
    );
    
    console.log('Tema cambiado a:', newTheme);
}

// Corrige el despliegue de los dropdowns
window.addEventListener('DOMContentLoaded', function() {
    // Asegurarse de que los dropdowns estén configurados correctamente
    const languageDropdown = document.getElementById('languageDropdown');
    if (languageDropdown) {
        languageDropdown.style.zIndex = '10001';
        languageDropdown.style.position = 'absolute';
        languageDropdown.style.top = '60px';
        languageDropdown.style.right = '10px';
    }
    
    const userDropdown = document.getElementById('userDropdown');
    if (userDropdown) {
        userDropdown.style.zIndex = '10001';
        userDropdown.style.position = 'absolute';
        userDropdown.style.top = '60px';
        userDropdown.style.right = '10px';
    }
    
    // Aplicar tema inicialmente
    const savedTheme = localStorage.getItem('theme') || 'light';
    if (savedTheme === 'dark') {
        document.body.style.background = '#181828';
    }
    
    console.log('Fixes aplicados correctamente');
});
