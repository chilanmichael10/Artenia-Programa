
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ProductoCarrito {
  idProducto: number;
  nombre: string;
  imagenUrl: string | null;
  precio: number;
  cantidad: number;
  subtotal: number;
}

export interface ResumenCarrito {
  idCarrito: number;
  estado: string;
  productos: ProductoCarrito[];
  cantidadProductos: number;
  total: number;
}

@Injectable({
  providedIn: 'root'
})
export class CarritoService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/carrito';

  private obtenerHeaders(): HttpHeaders {
    const token = sessionStorage.getItem('artenia_token');

    return new HttpHeaders({
      Authorization: `Bearer ${token ?? ''}`
    });
  }

  obtenerCarrito(): Observable<ResumenCarrito> {
    return this.http.get<ResumenCarrito>(
      this.apiUrl,
      { headers: this.obtenerHeaders() }
    );
  }

  agregarProducto(
    idProducto: number,
    cantidad: number = 1
  ): Observable<ResumenCarrito> {

    return this.http.post<ResumenCarrito>(
      `${this.apiUrl}/agregar`,
      { idProducto, cantidad },
      { headers: this.obtenerHeaders() }
    );
  }

  cambiarCantidad(
    idProducto: number,
    cantidad: number
  ): Observable<ResumenCarrito> {

    return this.http.put<ResumenCarrito>(
      `${this.apiUrl}/cantidad`,
      { idProducto, cantidad },
      { headers: this.obtenerHeaders() }
    );
  }

  eliminarProducto(
    idProducto: number
  ): Observable<ResumenCarrito> {

    return this.http.delete<ResumenCarrito>(
      `${this.apiUrl}/productos/${idProducto}`,
      { headers: this.obtenerHeaders() }
    );
  }
}
