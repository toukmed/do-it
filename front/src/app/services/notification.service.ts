import { Injectable } from '@angular/core';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly CTX = 'NotificationService';
  private permission: NotificationPermission = 'default';

  constructor(private logger: LoggingService) {
    if ('Notification' in window) {
      this.permission = Notification.permission;
      this.logger.debug(this.CTX, `Permission initiale des notifications : ${this.permission}`);
    } else {
      this.logger.warn(this.CTX, 'API Notification non supportée par ce navigateur');
    }
  }

  async requestPermission(): Promise<boolean> {
    if (!('Notification' in window)) {
      this.logger.warn(this.CTX, 'Demande de permission ignorée — API non supportée');
      return false;
    }
    if (this.permission === 'granted') return true;

    this.logger.info(this.CTX, 'Demande de permission pour les notifications');
    const result = await Notification.requestPermission();
    this.permission = result;
    this.logger.info(this.CTX, `Permission notifications : ${result}`);
    return result === 'granted';
  }

  notify(title: string, body: string, icon?: string): void {
    if (this.permission !== 'granted') {
      this.logger.debug(this.CTX, `Notification ignorée (permission=${this.permission}) : ${title}`);
      return;
    }

    this.logger.debug(this.CTX, `Envoi notification : ${title}`);
    const notification = new Notification(title, {
      body,
      icon: icon || '/favicon.ico',
      badge: '/favicon.ico',
      silent: false
    });

    setTimeout(() => notification.close(), 5000);
  }

  get isSupported(): boolean {
    return 'Notification' in window;
  }

  get isGranted(): boolean {
    return this.permission === 'granted';
  }
}
