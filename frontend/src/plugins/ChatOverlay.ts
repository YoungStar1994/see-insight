import { registerPlugin } from '@capacitor/core';

export interface ChatOverlayPlugin {
    start(): Promise<void>;
    stop(): Promise<void>;
}

const ChatOverlay = registerPlugin<ChatOverlayPlugin>('ChatOverlay');

export default ChatOverlay;
