package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.Usuario;
import com.boutique.uniformes.service.UsuarioService;
import com.boutique.uniformes.repository.RolRepository;
import com.boutique.uniformes.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final RolRepository rolRepository;

    @GetMapping
    public String listarUsuarios(Model model, Pageable pageable, RedirectAttributes redirectAttributes) {
        // Solo ADMINISTRADORES pueden gestionar usuarios
        if (!SecurityUtils.isAdmin()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para gestionar usuarios");
            return "redirect:/dashboard";
        }
        
        Page<Usuario> usuarios = usuarioService.obtenerUsuariosPaginados(pageable);
        model.addAttribute("usuarios", usuarios);
        return "admin/usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.isAdmin()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear usuarios");
            return "redirect:/dashboard";
        }
        
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolRepository.findAll());
        return "admin/usuarios/formulario";
    }

    @PostMapping
    public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario,
                                 BindingResult result,
                                 @RequestParam List<Long> roles,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (!SecurityUtils.isAdmin()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear/editar usuarios");
            return "redirect:/dashboard";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("roles", rolRepository.findAll());
            return "admin/usuarios/formulario";
        }
        usuario.setRoles(rolRepository.findAllById(roles));
        usuarioService.guardarUsuario(usuario);
        redirectAttributes.addFlashAttribute("success", "Usuario guardado correctamente");
        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.canDelete()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para eliminar usuarios");
            return "redirect:/usuarios";
        }
        
        usuarioService.eliminarUsuario(id);
        redirectAttributes.addFlashAttribute("success", "Usuario eliminado correctamente");
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        // Solo ADMIN puede editar, EMPLEADO solo puede editar su propio perfil
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !id.equals(currentUserId)) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para editar este usuario");
            return "redirect:/dashboard";
        }
        
        Usuario usuario = usuarioService.obtenerUsuarioPorId(id);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolRepository.findAll());
        return "admin/usuarios/formulario";
    }

    @PostMapping("/cambiar-estado/{id}")
    public String cambiarEstadoUsuario(@PathVariable Long id, @RequestParam Boolean activo, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.isAdmin()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para cambiar estado de usuarios");
            return "redirect:/usuarios";
        }
        
        usuarioService.cambiarEstadoUsuario(id, activo);
        redirectAttributes.addFlashAttribute("success", "Estado de usuario actualizado correctamente");
        return "redirect:/usuarios";
    }
}
