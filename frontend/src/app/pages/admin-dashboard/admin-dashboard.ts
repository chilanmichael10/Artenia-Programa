import { finalize, timeout } from 'rxjs';

import { CommonModule } from '@angular/common';

import {
  Component,
  ChangeDetectionStrategy,
  EventEmitter,
  Output,
  inject
} from '@angular/core';

import { FormsModule } from '@angular/forms';

import {
  ProductoService,
  Producto,
  Categoria
} from '../../services/producto.service';

import {
  InventarioService,
  Inventario,
  MovimientoInventario
} from '../../services/inventario.service';


@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.css', './admin-theme.css'],
  changeDetection: ChangeDetectionStrategy.Eager
})
export class AdminDashboardComponent {

  private productoService = inject(ProductoService);
  private inventarioService = inject(InventarioService);

  @Output() salir = new EventEmitter<void>();
  @Output() volver = new EventEmitter<void>();

  seccionActual: string = 'Resumen';
  modoTema: string = localStorage.getItem('artenia-tema') || 'automatico';

  get temaActivo(): string {
    if (this.modoTema !== 'automatico') return this.modoTema;

    const mes = new Date().toLocaleString('en-US', {
      timeZone: 'America/Guayaquil',
      month: 'numeric'
    });

    const numero = Number(mes);

    if (numero >= 1 && numero <= 4) return 'playera';
    if (numero >= 6 && numero <= 9) return 'ballenas';
    if (numero >= 11) return 'navidad';

    return 'clasico';
  }

  cambiarTema(modo: string): void {
    this.modoTema = modo;
    localStorage.setItem('artenia-tema', modo);
    window.dispatchEvent(new Event('artenia-tema-change'));
  }

  menu = [
    { nombre: 'Resumen', icono: '⌂' },
    { nombre: 'Productos', icono: '◇' },
    { nombre: 'Categorías', icono: '▦' },
    { nombre: 'Pedidos', icono: '▤' },
    { nombre: 'Inventario', icono: '▣' },
    { nombre: 'Ventas', icono: '$' },
    { nombre: 'Clientes', icono: '♙' },
    { nombre: 'Reportes', icono: '▥' }
  ];

  productos: Producto[] = [];
  categorias: Categoria[] = [];
  categoriasAdmin: Categoria[] = [];

  // INVENTARIO
inventarios: Inventario[] = [];
movimientos: MovimientoInventario[] = [];

cargandoInventario = false;
cargandoMovimientos = false;
guardandoMovimiento = false;

mostrarFormularioMovimiento = false;

tipoMovimiento: 'ENTRADA' | 'SALIDA' | 'AJUSTE' = 'ENTRADA';

inventarioSeleccionado: number | null = null;

formularioMovimiento = {
  cantidad: 1,
  motivo: ''
};

  cargandoCategorias = false;
  guardandoCategoria = false;
  mostrarFormularioCategoria = false;

  categoriaEditando: number | null = null;

  formularioCategoria = {
    nombre: '',
    descripcion: '',
    estado: true
  };

  cargando = false;
  guardando = false;
  mostrarFormulario = false;
  productoEditando: number | null = null;

  mensaje = '';
  error = '';

  formulario = this.nuevoFormulario();

  private nuevoFormulario(): Producto {
    return {
      categoria: null,
      nombre: '',
      descripcion: '',
      precio: 0,
      costo: null,
      imagenUrl: '',
      estado: true
    };
  }

  seleccionarSeccion(nombre: string): void {
  this.seccionActual = nombre;
  this.mensaje = '';
  this.error = '';

  if (nombre === 'Productos') {
    this.cargarProductos();
    this.cargarCategorias();
  }

  if (nombre === 'Categorías') {
    this.cargarCategoriasAdmin();
  }

  if (nombre === 'Inventario') {
    this.cargarInventario();
    this.cargarMovimientos();
  }
}


  cargarCategoriasAdmin(): void {
  this.cargandoCategorias = true;
  this.error = '';

  this.productoService.listarCategorias()
    .pipe(
      timeout({ first: 15000 }),
      finalize(() => {
        this.cargandoCategorias = false;
      })
    )
    .subscribe({
      next: respuesta => {
        this.categoriasAdmin = respuesta;

        // Actualiza también las categorías del formulario de productos.
        this.categorias = respuesta.filter(
          categoria => categoria.estado === true
        );

        console.log(
          'Categorías actualizadas:',
          respuesta.length
        );
      },
      error: error => {
        this.error = error.name === 'TimeoutError'
          ? 'La consulta de categorías tardó demasiado.'
          : 'No se pudieron cargar las categorías.';

        console.error('Error al cargar categorías:', error);
      }
    });
}

  abrirFormularioCategoria(): void {
    this.formularioCategoria = {
      nombre: '',
      descripcion: '',
      estado: true
    };

    this.categoriaEditando = null;
    this.mensaje = '';
    this.error = '';
    this.mostrarFormularioCategoria = true;
  }

  editarCategoria(categoria: Categoria): void {
    this.formularioCategoria = {
      nombre: categoria.nombre,
      descripcion: categoria.descripcion ?? '',
      estado: categoria.estado
    };

    this.categoriaEditando = categoria.idCategoria;
    this.mostrarFormularioCategoria = true;
    this.mensaje = '';
    this.error = '';
  }

  guardarCategoria(): void {
  const nombre = this.formularioCategoria.nombre.trim();

  if (!nombre) {
    this.error = 'El nombre de la categoría es obligatorio.';
    return;
  }

  if (this.guardandoCategoria) return;

  this.guardandoCategoria = true;
  this.error = '';
  this.mensaje = '';

  const estabaEditando = this.categoriaEditando !== null;

  const datos = {
    ...this.formularioCategoria,
    nombre
  };

  const peticion = estabaEditando
    ? this.productoService.actualizarCategoria(
        this.categoriaEditando!,
        datos
      )
    : this.productoService.guardarCategoria(datos);

  peticion.pipe(
    timeout({ first: 15000 }),
    finalize(() => {
      this.guardandoCategoria = false;
    })
  ).subscribe({
    next: () => {
      this.mensaje = estabaEditando
        ? 'Categoría actualizada correctamente.'
        : 'Categoría registrada correctamente.';

      this.mostrarFormularioCategoria = false;
      this.categoriaEditando = null;

      this.formularioCategoria = {
        nombre: '',
        descripcion: '',
        estado: true
      };

      this.cargarCategoriasAdmin();
    },
    error: error => {
      this.error = error.name === 'TimeoutError'
        ? 'La operación tardó demasiado.'
        : error.error?.message ||
          'No se pudo guardar la categoría.';

      console.error('Error al guardar categoría:', error);
    }
  });
}

  cambiarEstadoCategoria(categoria: Categoria): void {
  const nuevoEstado = !categoria.estado;

  this.error = '';
  this.mensaje = '';

  this.productoService.cambiarEstadoCategoria(
    categoria.idCategoria,
    nuevoEstado
  ).pipe(
    timeout({ first: 15000 })
  ).subscribe({
    next: () => {
      this.mensaje = nuevoEstado
        ? 'Categoría reactivada correctamente.'
        : 'Categoría desactivada correctamente.';

      this.cargarCategoriasAdmin();
    },
    error: error => {
      this.error = error.name === 'TimeoutError'
        ? 'La operación tardó demasiado.'
        : error.error?.message ||
          'No se pudo cambiar el estado de la categoría.';

      console.error('Error al cambiar estado:', error);
    }
  });
}

  cancelarFormularioCategoria(): void {
    this.mostrarFormularioCategoria = false;
    this.categoriaEditando = null;

    this.formularioCategoria = {
      nombre: '',
      descripcion: '',
      estado: true
    };

    this.error = '';
  }

  cargarProductos(): void {

    this.cargando = true;
    this.error = '';

    this.productoService.listarProductos()
      .pipe(
        timeout({ first: 15000 }),
        finalize(() => {
        this.cargando = false;
        })
      )
    .subscribe({

      next: respuesta => {

        this.productos = respuesta;

        console.log(
          'Catálogo actualizado:',
          this.productos.length,
          'productos'
        );

      },

      error: error => {

        this.error = error.name === 'TimeoutError'
          ? 'La consulta tardó demasiado. Intenta nuevamente.'
          : 'No se pudieron cargar los productos. Verifica el servidor.';

        console.error(
          'Error al actualizar catálogo:',
          error
        );

      }

    });

}

  cargarCategorias(): void {
  this.productoService.listarCategorias()
    .pipe(
      timeout({ first: 15000 })
    )
    .subscribe({
      next: respuesta => {
        this.categorias = respuesta.filter(
          categoria => categoria.estado === true
        );
      },
      error: error => {
        this.error = 'No se pudieron cargar las categorías.';
        console.error('Error al cargar categorías:', error);
      }
    });
}

  abrirFormulario(): void {
    this.formulario = this.nuevoFormulario();
    this.productoEditando = null;
    this.mensaje = '';
    this.error = '';
    this.mostrarFormulario = true;
  }

  editarProducto(producto: Producto): void {
    this.formulario = {
      idProducto: producto.idProducto,
      categoria: producto.categoria,
      nombre: producto.nombre,
      descripcion: producto.descripcion ?? '',
      precio: producto.precio,
      costo: producto.costo,
      imagenUrl: producto.imagenUrl ?? '',
      estado: producto.estado
    };

    this.productoEditando = producto.idProducto ?? null;
    this.mostrarFormulario = true;
    this.mensaje = '';
    this.error = '';
  }

  guardarProducto(): void {
    if (!this.formulario.nombre.trim()) {
      this.error = 'El nombre del producto es obligatorio.';
      return;
    }

    if (this.formulario.precio <= 0) {
      this.error = 'El precio de venta debe ser mayor que cero.';
      return;
    }

    if (
      this.formulario.costo !== null &&
      this.formulario.costo < 0
    ) {
      this.error = 'El costo no puede ser negativo.';
      return;
    }

    this.guardando = true;
    this.error = '';
    this.mensaje = '';

    const producto: Producto = {
      ...this.formulario,
      nombre: this.formulario.nombre.trim(),
      categoria: this.formulario.categoria
    };

    const peticion = this.productoEditando !== null
      ? this.productoService.actualizarProducto(
          this.productoEditando,
          producto
        )
      : this.productoService.guardarProducto(producto);

    peticion.subscribe({
      next: () => {
        this.guardando = false;
        this.mostrarFormulario = false;
        this.mensaje = this.productoEditando !== null
          ? 'Producto actualizado correctamente.'
          : 'Producto registrado correctamente.';

        this.productoEditando = null;
        this.formulario = this.nuevoFormulario();
        this.cargarProductos();
      },
      error: error => {
        this.guardando = false;
        this.error = error.status === 403
          ? 'No tienes permisos de administrador para esta operación.'
          : 'No se pudo guardar el producto. Revisa los datos y el servidor.';

        console.error('Error al guardar producto:', error);
      }
    });
  }

  desactivarProducto(producto: Producto): void {
    if (!producto.idProducto) {
      return;
    }

    const confirmar = window.confirm(
      `¿Deseas desactivar el producto "${producto.nombre}"?`
    );

    if (!confirmar) {
      return;
    }

    this.productoService.eliminarProducto(
      producto.idProducto
    ).subscribe({
      next: () => {
        this.mensaje = 'Producto desactivado correctamente.';
        this.error = '';
        this.cargarProductos();
      },
      error: error => {
        this.error = 'No se pudo desactivar el producto.';
        console.error('Error al desactivar:', error);
      }
    });
  }

  cancelarFormulario(): void {
    this.mostrarFormulario = false;
    this.productoEditando = null;
    this.formulario = this.nuevoFormulario();
    this.error = '';
  }

  // =====================================
// GESTIÓN DE INVENTARIO
// =====================================

cargarInventario(): void {
  this.cargandoInventario = true;
  this.error = '';

  this.inventarioService.listarInventario()
    .pipe(
      timeout({ first: 15000 }),
      finalize(() => {
        this.cargandoInventario = false;
      })
    )
    .subscribe({
      next: respuesta => {
        this.inventarios = respuesta;
        console.log('Inventario cargado:', respuesta);
      },
      error: error => {
        this.error = error.status === 403
          ? 'No tienes permisos para consultar el inventario.'
          : 'No se pudo cargar el inventario.';

        console.error('Error al cargar inventario:', error);
      }
    });
}

cargarMovimientos(): void {
  this.cargandoMovimientos = true;

  this.inventarioService.listarMovimientos()
    .pipe(
      timeout({ first: 15000 }),
      finalize(() => {
        this.cargandoMovimientos = false;
      })
    )
    .subscribe({
      next: respuesta => {
        this.movimientos = respuesta;
        console.log('Movimientos cargados:', respuesta);
      },
      error: error => {
        console.error('Error al cargar movimientos:', error);
      }
    });
}

abrirFormularioMovimiento(
  inventario: Inventario,
  tipo: 'ENTRADA' | 'SALIDA' | 'AJUSTE'
): void {
  this.inventarioSeleccionado = inventario.idInventario;
  this.tipoMovimiento = tipo;

  this.formularioMovimiento = {
    cantidad: 1,
    motivo: ''
  };

  this.mensaje = '';
  this.error = '';
  this.mostrarFormularioMovimiento = true;
}

cancelarMovimiento(): void {
  this.mostrarFormularioMovimiento = false;
  this.inventarioSeleccionado = null;

  this.formularioMovimiento = {
    cantidad: 1,
    motivo: ''
  };
}

registrarMovimiento(): void {
  if (!this.inventarioSeleccionado) {
    this.error = 'Selecciona un inventario.';
    return;
  }

  if (
    !Number.isInteger(this.formularioMovimiento.cantidad) ||
    this.formularioMovimiento.cantidad <= 0
  ) {
    this.error = 'La cantidad debe ser un número entero mayor que cero.';
    return;
  }

  if (!this.formularioMovimiento.motivo.trim()) {
    this.error = 'Debes indicar el motivo del movimiento.';
    return;
  }

  this.guardandoMovimiento = true;
  this.error = '';
  this.mensaje = '';

  this.inventarioService.registrarMovimiento({
    inventario: {
      idInventario: this.inventarioSeleccionado
    },
    tipoMovimiento: this.tipoMovimiento,
    cantidad: this.formularioMovimiento.cantidad,
    motivo: this.formularioMovimiento.motivo.trim()
  })
  .pipe(
    timeout({ first: 15000 }),
    finalize(() => {
      this.guardandoMovimiento = false;
    })
  )
  .subscribe({
    next: () => {
      this.mensaje = 'Movimiento registrado correctamente.';

      this.cancelarMovimiento();
      this.cargarInventario();
      this.cargarMovimientos();
    },
    error: error => {
      this.error = error.error?.message ||
        'No se pudo registrar el movimiento.';

      console.error('Error al registrar movimiento:', error);
    }
  });
}

}
