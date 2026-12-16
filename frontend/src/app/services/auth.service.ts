
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface Usuario {
  idUsuario: number;
  idRol: number;
  nombres: string;
  apellidos: string;
  correo: string;
  telefono: string | null;
  estado: boolean;
}

export interface LoginRequest {
  correo: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  usuario: Usuario;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private http = inject(HttpClient);

  private apiUrl = 'http://localhost:8080/api/usuarios';

  iniciarSesion(datos: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      datos
    ).pipe(
      tap(respuesta => {
        sessionStorage.setItem('artenia_token', respuesta.token);
        sessionStorage.setItem('artenia_tipo', respuesta.tipo);
        sessionStorage.setItem(
          'artenia_usuario',
          JSON.stringify(respuesta.usuario)
        );
      })
    );
  }

  obtenerToken(): string | null {
    return sessionStorage.getItem('artenia_token');
  }

  obtenerUsuario(): Usuario | null {
    const usuario = sessionStorage.getItem('artenia_usuario');

    return usuario ? JSON.parse(usuario) as Usuario : null;
  }

  estaAutenticado(): boolean {
    return !!this.obtenerToken();
  }

  cerrarSesion(): void {
    sessionStorage.removeItem('artenia_token');
    sessionStorage.removeItem('artenia_tipo');
    sessionStorage.removeItem('artenia_usuario');
  }
}
