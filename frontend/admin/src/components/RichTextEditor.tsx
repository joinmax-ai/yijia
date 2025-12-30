import React, { useState, useEffect } from 'react';
import '@wangeditor/editor/dist/css/style.css';
import { Editor, Toolbar } from '@wangeditor/editor-for-react';
import type { IDomEditor, IEditorConfig, IToolbarConfig } from '@wangeditor/editor';
import { message } from 'antd';

interface RichTextEditorProps {
  value?: string;
  onChange?: (value: string) => void;
}

const RichTextEditor: React.FC<RichTextEditorProps> = ({ value, onChange }) => {
  const [editor, setEditor] = useState<IDomEditor | null>(null); // 存储 editor 实例
  const [html, setHtml] = useState(value || ''); // 编辑器内容

  // 及时销毁 editor ，重要！
  useEffect(() => {
    return () => {
      if (editor == null) return;
      editor.destroy();
      setEditor(null);
    };
  }, [editor]);

  // 同步 value
  useEffect(() => {
    if (value !== html) {
        setHtml(value || '');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [value]);

  // 工具栏配置
  const toolbarConfig: Partial<IToolbarConfig> = {}; // 显示所有菜单

  // 编辑器配置
  const editorConfig: Partial<IEditorConfig> = {
    placeholder: '请输入内容...',
    MENU_CONF: {
        uploadImage: {
            server: '/admin/common/upload', // 上传图片地址
            fieldName: 'file',
            maxFileSize: 5 * 1024 * 1024,
            maxNumberOfFiles: 10,
            allowedFileTypes: ['image/*'],
            headers: {
                Authorization: `Bearer ${localStorage.getItem('token') || ''}`,
            },
            timeout: 30 * 1000, 
            // 自定义插入图片
            // eslint-disable-next-line @typescript-eslint/no-explicit-any
            customInsert(res: any, insertFn: any) {
                if (res.success) {
                    const url = res.result.url || res.result;
                    insertFn(url, '', '');
                } else {
                    message.error(res.desc || '上传图片失败');
                }
            },
            // 单个文件上传失败
            // eslint-disable-next-line @typescript-eslint/no-explicit-any
            onFailed(file: File) {
                message.error(`${file.name} 上传失败`);
            },
            // 上传错误，或者触发 timeout 
            // eslint-disable-next-line @typescript-eslint/no-explicit-any
            onError(file: File) {
               message.error(`${file.name} 上传出错`);
            },
        }
    }
  };
  
  // 处理内容变化
  const handleChange = (editor: IDomEditor) => {
    const newHtml = editor.getHtml();
    setHtml(newHtml);
    onChange?.(newHtml);
  };

  return (
    <div style={{ border: '1px solid #ccc', zIndex: 100, background: '#fff' }}>
      <Toolbar
        editor={editor}
        defaultConfig={toolbarConfig}
        mode="default"
        style={{ borderBottom: '1px solid #ccc' }}
      />
      <Editor
        defaultConfig={editorConfig}
        value={html}
        onCreated={setEditor}
        onChange={handleChange}
        mode="default"
        style={{ height: '500px', overflowY: 'hidden' }}
      />
    </div>
  );
};

export default RichTextEditor;
