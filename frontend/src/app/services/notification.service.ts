import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, forkJoin, firstValueFrom, tap } from 'rxjs';

export interface UserNotification {
  id: number;
  type: string;
  title: string;
  message: string;
  link: string | null;
  read: boolean;
  createdAt: string;
}

interface UnreadCountResponse {
  unreadCount: number;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/notifications';
  private readonly notificationsState = new BehaviorSubject<UserNotification[]>([]);
  private readonly unreadCountState = new BehaviorSubject(0);
  private readonly errorState = new BehaviorSubject('');
  private activeController: AbortController | null = null;
  private activeToken: string | null = null;

  readonly notifications$ = this.notificationsState.asObservable();
  readonly unreadCount$ = this.unreadCountState.asObservable();
  readonly error$ = this.errorState.asObservable();

  start(token: string): void {
    if (this.activeController && this.activeToken === token) {
      return;
    }

    this.stop();
    const controller = new AbortController();
    this.activeController = controller;
    this.activeToken = token;
    void this.connect(token, controller);
  }

  stop(): void {
    this.activeController?.abort();
    this.activeController = null;
    this.activeToken = null;
    this.notificationsState.next([]);
    this.unreadCountState.next(0);
    this.errorState.next('');
  }

  markRead(id: number) {
    return this.http.patch<UserNotification>(`${this.apiUrl}/${id}/read`, {}).pipe(
      tap(updated => {
        const existing = this.notificationsState.value.find(item => item.id === id);
        this.notificationsState.next(this.notificationsState.value.map(item =>
          item.id === id ? updated : item,
        ));
        if (existing && !existing.read) {
          this.unreadCountState.next(Math.max(0, this.unreadCountState.value - 1));
        }
      }),
    );
  }

  private async connect(token: string, controller: AbortController): Promise<void> {
    while (!controller.signal.aborted) {
      try {
        const response = await fetch(`${this.apiUrl}/stream`, {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal,
        });

        if (response.status === 401 || response.status === 403) {
          this.errorState.next('Your session expired. Please sign in again.');
          return;
        }
        if (!response.ok || !response.body) {
          throw new Error(`Notification stream returned HTTP ${response.status}`);
        }

        try {
          await this.refresh(controller);
          this.errorState.next('');
        } catch (error) {
          if (controller.signal.aborted) {
            return;
          }
          console.error('Unable to load notifications:', error);
          this.errorState.next('Notifications could not be loaded.');
        }

        await this.readEvents(response.body, controller.signal);
      } catch (error) {
        if (controller.signal.aborted) {
          return;
        }
        console.error('Notification stream disconnected:', error);
        this.errorState.next('Live notifications disconnected. Reconnecting...');
      }

      if (!controller.signal.aborted) {
        await new Promise(resolve => setTimeout(resolve, 3000));
      }
    }
  }

  private async refresh(controller: AbortController): Promise<void> {
    const { notifications, unread } = await firstValueFrom(forkJoin({
      notifications: this.http.get<UserNotification[]>(this.apiUrl),
      unread: this.http.get<UnreadCountResponse>(`${this.apiUrl}/unread-count`),
    }));
    if (controller.signal.aborted) {
      return;
    }
    this.notificationsState.next(notifications);
    this.unreadCountState.next(unread.unreadCount);
  }

  private async readEvents(
    body: ReadableStream<Uint8Array>,
    signal: AbortSignal,
  ): Promise<void> {
    const reader = body.getReader();
    const decoder = new TextDecoder();
    let buffer = '';

    while (!signal.aborted) {
      const { done, value } = await reader.read();
      if (done) {
        return;
      }
      buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n');

      let boundary = buffer.indexOf('\n\n');
      while (boundary !== -1) {
        this.handleEvent(buffer.slice(0, boundary));
        buffer = buffer.slice(boundary + 2);
        boundary = buffer.indexOf('\n\n');
      }
    }
  }

  private handleEvent(eventBlock: string): void {
    let eventName = 'message';
    const data: string[] = [];
    for (const line of eventBlock.split('\n')) {
      if (line.startsWith('event:')) {
        eventName = line.slice(6).trim();
      } else if (line.startsWith('data:')) {
        data.push(line.slice(5).trimStart());
      }
    }
    if (eventName !== 'notification' || data.length === 0) {
      return;
    }

    try {
      const notification = JSON.parse(data.join('\n')) as UserNotification;
      if (this.notificationsState.value.some(item => item.id === notification.id)) {
        return;
      }
      this.notificationsState.next(
        [notification, ...this.notificationsState.value].slice(0, 50),
      );
      if (!notification.read) {
        this.unreadCountState.next(this.unreadCountState.value + 1);
      }
    } catch (error) {
      console.error('Unable to parse notification event:', error);
      this.errorState.next('A live notification could not be displayed.');
    }
  }
}
