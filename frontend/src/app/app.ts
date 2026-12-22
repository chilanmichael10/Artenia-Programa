
import {
  Component,
  ChangeDetectionStrategy,
  inject,
  OnInit,
  HostListener
} from '@angular/core';

import { AuthService, Usuario } from './services/auth.service';
import { AdminDashboardComponent } from './pages/admin-dashboard/admin-dashboard';
import { ProductoService } from './services/producto.service';

import {
  CarritoService,
  ResumenCarrito
} from './services/carrito.service';

import {
  RecuperacionContrasenaService
} from './services/recuperacion-contrasena.service';

import { RegistroService } from './services/registro.service';

interface ProductoVista {
  id: number;
  nombre: string;
  categoria: string;
  precio: number;
  imagen: string;
  etiqueta: string;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [AdminDashboardComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
  host: { '[attr.data-season]': 'temaActivo' },
  changeDetection: ChangeDetectionStrategy.Eager
})
export class App implements OnInit {

  private authService = inject(AuthService);
  private productoService = inject(ProductoService);
  private carritoService = inject(CarritoService);
  private recuperacionService = inject(RecuperacionContrasenaService);
  private registroService = inject(RegistroService);

  // INICIO DE SESION
  loginAbierto = false;
  loginCorreo = '';
  loginPassword = '';
  loginCargando = false;
  loginError = '';

  // REGISTRO DE CLIENTES
  registroAbierto = false;
  registroNombres = '';
  registroApellidos = '';
  registroCorreo = '';
  registroTelefono = '';
  registroPassword = '';
  registroConfirmarPassword = '';
  registroCargando = false;
  registroError = '';
  registroMensaje = '';

  // RECUPERACION DE CONTRASEÑA
  recuperacionAbierta = false;
  recuperacionCorreo = '';
  recuperacionCargando = false;
  recuperacionMensaje = '';
  recuperacionError = '';

  // RESTABLECIMIENTO DE CONTRASEÑA
  restablecimientoAbierto = false;
  tokenRecuperacion = '';
  nuevaPassword = '';
  confirmarPassword = '';
  restablecimientoCargando = false;
  restablecimientoMensaje = '';
  restablecimientoError = '';

  // USUARIO Y PANEL ADMINISTRATIVO
  usuarioActual: Usuario | null = this.authService.obtenerUsuario();

  dashboardAbierto = this.usuarioActual?.idRol === 1;
  modoTema = localStorage.getItem('artenia-tema') || 'automatico';

  get temaActivo(): string {
    if (this.modoTema !== 'automatico') return this.modoTema;

    const mes = Number(new Date().toLocaleString('en-US', {
      timeZone: 'America/Guayaquil',
      month: 'numeric'
    }));

    if (mes >= 1 && mes <= 4) return 'playera';
    if (mes >= 6 && mes <= 9) return 'ballenas';
    if (mes >= 11) return 'navidad';

    return 'clasico';
  }

  @HostListener('window:artenia-tema-change')
  actualizarTema(): void {
    this.modoTema = localStorage.getItem('artenia-tema') || 'automatico';
  }

  // TIENDA
  busqueda = '';
  categoriaSeleccionada = 'Todos';
  cantidadCarrito = 0;
  menuAbierto = false;

  carrito: ResumenCarrito | null = null;
  carritoCargando = false;

  categorias: string[] = ['Todos'];
  productos: ProductoVista[] = [];

  ngOnInit(): void {

    this.cargarCatalogo();

    // Detectar si el cliente llega desde el enlace
    // de recuperación enviado a su correo.
    const parametros = new URLSearchParams(
      window.location.search
    );

    const token = parametros.get('token');

    if (token) {
      this.tokenRecuperacion = token;
      this.restablecimientoAbierto = true;
      this.loginAbierto = false;
    }

    if (this.usuarioActual?.idRol === 2) {
      this.cargarCarrito();
    }
  }

  // ==============================
  // CATALOGO DE PRODUCTOS
  // ==============================

  cargarCatalogo(): void {

    this.productoService.listarCategorias().subscribe({
      next: respuesta => {
        const categoriasActivas = respuesta
          .filter(categoria => categoria.estado !== false)
          .map(categoria => categoria.nombre);

        this.categorias = ['Todos', ...categoriasActivas];
      },
      error: error => {
        console.error('Error al cargar categorías:', error);
      }
    });

    this.productoService.listarProductos().subscribe({
      next: respuesta => {

        this.productos = respuesta
          .filter(producto => producto.estado !== false)
          .map(producto => ({
            id: producto.idProducto ?? 0,
            nombre: producto.nombre,
            categoria: producto.categoria?.nombre ?? 'Sin categoría',
            precio: Number(producto.precio),
            imagen: producto.imagenUrl ||
              'https://images.unsplash.com/photo-1617038220319-276d3cfab638?w=700',
            etiqueta: 'ARTENIA'
          }));

      },
      error: error => {
        console.error('Error al cargar productos:', error);
      }
    });
  }

  // ==============================
  // GESTION DEL CARRITO
  // ==============================

  cargarCarrito(): void {

    if (!this.authService.estaAutenticado()) {
      return;
    }

    this.carritoCargando = true;

    this.carritoService.obtenerCarrito().subscribe({

      next: respuesta => {
        this.carrito = respuesta;
        this.cantidadCarrito = respuesta.cantidadProductos;
        this.carritoCargando = false;
      },

      error: error => {
        this.carritoCargando = false;
        console.error('Error al consultar el carrito:', error);
      }

    });
  }

  agregarAlCarrito(producto: ProductoVista): void {

    if (!this.usuarioActual || this.usuarioActual.idRol !== 2) {
      alert('Inicia sesión como cliente para agregar productos al carrito.');
      this.abrirLogin();
      return;
    }

    if (this.carritoCargando) {
      return;
    }

    this.carritoCargando = true;

    this.carritoService.agregarProducto(producto.id, 1).subscribe({

      next: respuesta => {

        this.carrito = respuesta;
        this.cantidadCarrito = respuesta.cantidadProductos;
        this.carritoCargando = false;

        alert(producto.nombre + ' agregado correctamente al carrito.');

      },

      error: error => {

        this.carritoCargando = false;

        console.error('Error al agregar producto:', error);

        const mensaje = error.error?.detail ||
          error.error?.message ||
          'No se pudo agregar el producto. Comprueba las existencias.';

        alert(mensaje);

      }

    });
  }

  // ==============================
  // INICIO DE SESION
  // ==============================

  abrirLogin(): void {
    this.loginAbierto = true;
    this.loginError = '';
  }

  cerrarLogin(): void {
    this.loginAbierto = false;
    this.loginError = '';
  }

  actualizarCorreo(event: Event): void {
    this.loginCorreo = (event.target as HTMLInputElement).value;
  }

  actualizarPassword(event: Event): void {
    this.loginPassword = (event.target as HTMLInputElement).value;
  }

  iniciarSesion(event: Event): void {

    event.preventDefault();
    this.loginError = '';

    if (!this.loginCorreo.trim() || !this.loginPassword) {
      this.loginError = 'Ingresa tu correo y contraseña.';
      return;
    }

    this.loginCargando = true;

    this.authService.iniciarSesion({
      correo: this.loginCorreo.trim(),
      password: this.loginPassword
    }).subscribe({

      next: respuesta => {

        this.usuarioActual = respuesta.usuario;

        this.loginCargando = false;
        this.loginAbierto = false;
        this.loginPassword = '';

        if (respuesta.usuario.idRol === 1) {
          this.dashboardAbierto = true;
        } else {
          this.dashboardAbierto = false;
          this.cargarCatalogo();

          if (respuesta.usuario.idRol === 2) {
            this.cargarCarrito();
          }

          alert('¡Bienvenido/a a ARTENIA!');
        }

      },

      error: error => {

        this.loginCargando = false;

        this.loginError =
          error.status === 401 || error.status === 403
            ? 'Correo o contraseña incorrectos.'
            : error.status === 0
              ? 'No se pudo conectar con el servidor.'
              : 'No se pudo iniciar sesión. Intenta nuevamente.';

      }

    });
  }

  // ==============================
  // REGISTRO DE CLIENTES
  // ==============================

  abrirRegistro(): void {

    this.loginAbierto = false;
    this.registroAbierto = true;

    this.registroError = '';
    this.registroMensaje = '';

    this.registroNombres = '';
    this.registroApellidos = '';
    this.registroCorreo = this.loginCorreo;
    this.registroTelefono = '';
    this.registroPassword = '';
    this.registroConfirmarPassword = '';
  }

  cerrarRegistro(): void {

    this.registroAbierto = false;
    this.registroError = '';
    this.registroMensaje = '';

  }

  actualizarRegistroNombres(event: Event): void {
    this.registroNombres =
      (event.target as HTMLInputElement).value;
  }

  actualizarRegistroApellidos(event: Event): void {
    this.registroApellidos =
      (event.target as HTMLInputElement).value;
  }

  actualizarRegistroCorreo(event: Event): void {
    this.registroCorreo =
      (event.target as HTMLInputElement).value;
  }

  actualizarRegistroTelefono(event: Event): void {
    this.registroTelefono =
      (event.target as HTMLInputElement).value;
  }

  actualizarRegistroPassword(event: Event): void {
    this.registroPassword =
      (event.target as HTMLInputElement).value;
  }

  actualizarRegistroConfirmarPassword(event: Event): void {
    this.registroConfirmarPassword =
      (event.target as HTMLInputElement).value;
  }

  registrarCuenta(event: Event): void {

    event.preventDefault();

    this.registroError = '';
    this.registroMensaje = '';

    const nombres = this.registroNombres.trim();
    const apellidos = this.registroApellidos.trim();
    const correo = this.registroCorreo.trim().toLowerCase();
    const telefono = this.registroTelefono.trim();

    if (!nombres || !apellidos || !correo) {
      this.registroError =
        'Completa todos los campos obligatorios.';
      return;
    }

    if (this.registroPassword.length < 8 ||
        this.registroPassword.length > 72) {
      this.registroError =
        'La contraseña debe tener entre 8 y 72 caracteres.';
      return;
    }

    if (this.registroPassword !== this.registroConfirmarPassword) {
      this.registroError =
        'Las contraseñas no coinciden.';
      return;
    }

    this.registroCargando = true;

    this.registroService.registrar({

      idRol: 2,
      nombres,
      apellidos,
      correo,
      password: this.registroPassword,
      telefono: telefono || null

    }).subscribe({

      next: respuesta => {

        this.registroCargando = false;

        this.registroMensaje =
          '¡Tu cuenta ARTENIA ha sido creada correctamente! Ya puedes iniciar sesión.';

        this.loginCorreo = respuesta.correo;

        this.registroNombres = '';
        this.registroApellidos = '';
        this.registroCorreo = '';
        this.registroTelefono = '';
        this.registroPassword = '';
        this.registroConfirmarPassword = '';

      },

      error: error => {

        this.registroCargando = false;

        console.error('Error al registrar cliente:', error);

        this.registroError =
          error.status === 0
            ? 'No se pudo conectar con el servidor.'
            : error.error?.detail ||
              error.error?.message ||
              'No se pudo crear la cuenta. Verifica tus datos e inténtalo nuevamente.';

      }

    });
  }

  volverAlLoginDesdeRegistro(): void {

    this.registroAbierto = false;
    this.loginAbierto = true;

    this.loginError = '';
    this.loginPassword = '';

    this.registroError = '';
    this.registroMensaje = '';

  }

  // ==============================
  // RECUPERACION DE CONTRASEÑA
  // ==============================

  abrirRecuperacion(): void {

    this.loginAbierto = false;
    this.recuperacionAbierta = true;

    this.recuperacionError = '';
    this.recuperacionMensaje = '';
    this.recuperacionCorreo = this.loginCorreo;

  }

  cerrarRecuperacion(): void {

    this.recuperacionAbierta = false;
    this.recuperacionError = '';
    this.recuperacionMensaje = '';

  }

  actualizarCorreoRecuperacion(event: Event): void {

    this.recuperacionCorreo =
      (event.target as HTMLInputElement).value;

  }

  solicitarRecuperacion(event: Event): void {

    event.preventDefault();

    this.recuperacionError = '';
    this.recuperacionMensaje = '';

    const correo = this.recuperacionCorreo.trim();

    if (!correo) {
      this.recuperacionError =
        'Ingresa tu correo electrónico.';
      return;
    }

    const formatoCorreo =
      /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!formatoCorreo.test(correo)) {
      this.recuperacionError =
        'Ingresa un correo electrónico válido.';
      return;
    }

    this.recuperacionCargando = true;

    this.recuperacionService
      .solicitarRecuperacion(correo)
      .subscribe({

        next: respuesta => {

          this.recuperacionCargando = false;

          this.recuperacionMensaje =
            respuesta.mensaje ||
            'Si el correo está registrado, recibirás un enlace de recuperación.';

        },

        error: error => {

          this.recuperacionCargando = false;

          console.error(
            'Error al solicitar recuperación:',
            error
          );

          this.recuperacionError =
            error.status === 0
              ? 'No se pudo conectar con el servidor.'
              : error.error?.detail ||
                'No se pudo procesar la solicitud. Intenta nuevamente.';

        }

      });
  }

  // ==============================
  // RESTABLECER CONTRASEÑA
  // ==============================

  actualizarNuevaPassword(event: Event): void {

    this.nuevaPassword =
      (event.target as HTMLInputElement).value;

  }

  actualizarConfirmarPassword(event: Event): void {

    this.confirmarPassword =
      (event.target as HTMLInputElement).value;

  }

  restablecerContrasena(event: Event): void {

    event.preventDefault();

    this.restablecimientoError = '';
    this.restablecimientoMensaje = '';

    if (!this.tokenRecuperacion) {
      this.restablecimientoError =
        'El enlace de recuperación no contiene un token válido.';
      return;
    }

    if (
      this.nuevaPassword.length < 8 ||
      this.nuevaPassword.length > 72
    ) {
      this.restablecimientoError =
        'La contraseña debe tener entre 8 y 72 caracteres.';
      return;
    }

    if (this.nuevaPassword !== this.confirmarPassword) {
      this.restablecimientoError =
        'Las contraseñas no coinciden.';
      return;
    }

    this.restablecimientoCargando = true;

    this.recuperacionService
      .restablecerContrasena(
        this.tokenRecuperacion,
        this.nuevaPassword
      )
      .subscribe({

        next: respuesta => {

          this.restablecimientoCargando = false;

          this.restablecimientoMensaje =
            respuesta.mensaje ||
            'Contraseña actualizada correctamente.';

          this.nuevaPassword = '';
          this.confirmarPassword = '';
          this.tokenRecuperacion = '';

          window.history.replaceState(
            {},
            document.title,
            window.location.pathname
          );

        },

        error: error => {

          this.restablecimientoCargando = false;

          console.error(
            'Error al restablecer contraseña:',
            error
          );

          this.restablecimientoError =
            error.status === 0
              ? 'No se pudo conectar con el servidor.'
              : error.error?.detail ||
                'El enlace es inválido o ha vencido. Solicita uno nuevo.';

        }

      });
  }

  volverAlLogin(): void {

    this.recuperacionAbierta = false;
    this.restablecimientoAbierto = false;

    this.loginAbierto = true;

    this.loginError = '';
    this.recuperacionError = '';
    this.restablecimientoError = '';

    this.recuperacionMensaje = '';
    this.restablecimientoMensaje = '';

    this.nuevaPassword = '';
    this.confirmarPassword = '';
    this.tokenRecuperacion = '';

    window.history.replaceState(
      {},
      document.title,
      window.location.pathname
    );

  }

  // ==============================
  // CERRAR SESION
  // ==============================

  cerrarSesion(): void {

    this.authService.cerrarSesion();

    this.usuarioActual = null;
    this.dashboardAbierto = false;

    this.loginCorreo = '';
    this.loginPassword = '';
    this.loginError = '';

    this.categoriaSeleccionada = 'Todos';
    this.busqueda = '';
    this.menuAbierto = false;

    this.carrito = null;
    this.cantidadCarrito = 0;

    alert('Sesión cerrada correctamente.');

  }

  volverTienda(): void {

    this.usuarioActual = this.authService.obtenerUsuario();
    this.dashboardAbierto = false;

    this.cargarCatalogo();

    if (this.usuarioActual?.idRol === 2) {
      this.cargarCarrito();
    }

  }

  // ==============================
  // BUSQUEDA Y CATEGORIAS
  // ==============================

  get productosFiltrados(): ProductoVista[] {

    return this.productos.filter(producto => {

      const coincideCategoria =
        this.categoriaSeleccionada === 'Todos' ||
        producto.categoria === this.categoriaSeleccionada;

      const coincideBusqueda =
        producto.nombre.toLowerCase()
          .includes(this.busqueda.toLowerCase());

      return coincideCategoria && coincideBusqueda;

    });

  }

  seleccionarCategoria(categoria: string): void {
    this.categoriaSeleccionada = categoria;
  }

  buscarProductos(event: Event): void {

    const elemento = event.target as HTMLInputElement;
    this.busqueda = elemento.value;

  }

  alternarMenu(): void {
    this.menuAbierto = !this.menuAbierto;
  }

}
