
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

export interface Categoria {
  idCategoria: number;
  nombre: string;
  descripcion: string | null;
  estado: boolean;
}

export interface Producto {
  idProducto?: number;
  categoria: Categoria | null;
  nombre: string;
  descripcion: string;
  precio: number;
  costo: number | null;
  imagenUrl: string | null;
  estado: boolean;
  fechaRegistro?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProductoService {

  private http = inject(HttpClient);
  private auth = inject(AuthService);

  private apiUrl = 'http://localhost:8080/api';

  private obtenerHeaders(): HttpHeaders {
    const token = this.auth.obtenerToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token ?? ''}`
    });
  }

  listarProductos(): Observable<Producto[]> {
    return this.http.get<Producto[]>(
      `${this.apiUrl}/productos`
    );
  }

  listarCategorias(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(
      `${this.apiUrl}/categorias`
    );
  }


  guardarCategoria(categoria: Partial<Categoria>): Observable<Categoria> {
    return this.http.post<Categoria>(
      `${this.apiUrl}/categorias`,
      categoria,
      { headers: this.obtenerHeaders() }
    );
  }

  actualizarCategoria(
    id: number,
    categoria: Partial<Categoria>
  ): Observable<Categoria> {
    return this.http.put<Categoria>(
      `${this.apiUrl}/categorias/${id}`,
      categoria,
      { headers: this.obtenerHeaders() }
    );
  }

  cambiarEstadoCategoria(
    id: number,
    activo: boolean
  ): Observable<Categoria> {
    return this.http.put<Categoria>(
      `${this.apiUrl}/categorias/${id}/estado?activo=${activo}`,
      {},
      { headers: this.obtenerHeaders() }
    );
  }

  guardarProducto(producto: Producto): Observable<Producto> {
    return this.http.post<Producto>(
      `${this.apiUrl}/productos`,
      producto,
      { headers: this.obtenerHeaders() }
    );
  }

  actualizarProducto(
    id: number,
    producto: Producto
  ): Observable<Producto> {
    return this.http.put<Producto>(
      `${this.apiUrl}/productos/${id}`,
      producto,
      { headers: this.obtenerHeaders() }
    );
  }

  eliminarProducto(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/productos/${id}`,
      { headers: this.obtenerHeaders() }
    );
  }
}
