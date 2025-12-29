import React, { useState, useCallback } from 'react';

interface ConfirmDialogProps {
    visible: boolean;
    title?: string;
    content: string;
    confirmText?: string;
    cancelText?: string;
    onConfirm: () => void;
    onCancel: () => void;
}

export const ConfirmDialog: React.FC<ConfirmDialogProps> = ({
    visible,
    title = '提示',
    content,
    confirmText = '确定',
    cancelText = '取消',
    onConfirm,
    onCancel
}) => {
    if (!visible) return null;

    return (
        <div style={{
            position: 'fixed',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            background: 'rgba(0,0,0,0.5)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 9999
        }}>
            <div style={{
                background: '#fff',
                borderRadius: 12,
                width: '80%',
                maxWidth: 300,
                overflow: 'hidden'
            }}>
                <div style={{ padding: '24px 20px', textAlign: 'center' }}>
                    {title && (
                        <div style={{ 
                            fontSize: 17, 
                            fontWeight: 600, 
                            marginBottom: 12,
                            color: '#333'
                        }}>
                            {title}
                        </div>
                    )}
                    <div style={{ 
                        fontSize: 15, 
                        color: '#666',
                        lineHeight: 1.5
                    }}>
                        {content}
                    </div>
                </div>
                <div style={{ 
                    display: 'flex', 
                    borderTop: '1px solid #eee'
                }}>
                    <button
                        onClick={onCancel}
                        style={{
                            flex: 1,
                            padding: '14px 0',
                            border: 'none',
                            background: 'transparent',
                            fontSize: 16,
                            color: '#999',
                            cursor: 'pointer',
                            borderRight: '1px solid #eee'
                        }}
                    >
                        {cancelText}
                    </button>
                    <button
                        onClick={onConfirm}
                        style={{
                            flex: 1,
                            padding: '14px 0',
                            border: 'none',
                            background: 'transparent',
                            fontSize: 16,
                            fontWeight: 600,
                            color: 'var(--primary-color, #ff6b35)',
                            cursor: 'pointer'
                        }}
                    >
                        {confirmText}
                    </button>
                </div>
            </div>
        </div>
    );
};

// Hook for easy usage
export const useConfirmDialog = () => {
    const [dialogState, setDialogState] = useState<{
        visible: boolean;
        content: string;
        title?: string;
        onConfirm?: () => void;
    }>({
        visible: false,
        content: ''
    });

    const showConfirm = useCallback((options: {
        content: string;
        title?: string;
        onConfirm: () => void;
    }) => {
        setDialogState({
            visible: true,
            ...options
        });
    }, []);

    const hideConfirm = useCallback(() => {
        setDialogState(prev => ({ ...prev, visible: false }));
    }, []);

    const handleConfirm = useCallback(() => {
        dialogState.onConfirm?.();
        hideConfirm();
    // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [dialogState.onConfirm]);

    const ConfirmDialogComponent = (
        <ConfirmDialog
            visible={dialogState.visible}
            title={dialogState.title}
            content={dialogState.content}
            onConfirm={handleConfirm}
            onCancel={hideConfirm}
        />
    );

    return { showConfirm, ConfirmDialogComponent };
};

export default ConfirmDialog;
