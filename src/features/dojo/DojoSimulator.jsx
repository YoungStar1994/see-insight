import { simulateChat } from '../decoder/api/openRouterService';

const DojoSimulator = () => {
    const [messages, setMessages] = useState([
        { id: 1, sender: 'bot', text: '我是模拟的“控制型伴侣”人格。你可以试着向我提出你想周末自己出去玩。看我会怎么回应你。', persona: 'Control Freak' }
    ]);
    const [input, setInput] = useState('');
    const [isTyping, setIsTyping] = useState(false);
    const messagesEndRef = useRef(null);

    const handleSend = async () => {
        if (!input.trim() || isTyping) return;

        const userMsg = { id: Date.now(), sender: 'user', text: input };
        const updatedMessages = [...messages, userMsg];

        setMessages(updatedMessages);
        setInput('');
        setIsTyping(true);

        try {
            // 获取 AI 回复
            const aiResponseText = await simulateChat(input, messages, "Control Freak");

            const botMsg = {
                id: Date.now() + 1,
                sender: 'bot',
                text: aiResponseText
            };
            setMessages(prev => [...prev, botMsg]);
        } catch (error) {
            console.error("Dojo AI Error:", error);
            const errorMsg = {
                id: Date.now() + 1,
                sender: 'bot',
                text: "（连接中断）抱歉，我刚才走神了。请检查网络后再试一次。",
                isError: true
            };
            setMessages(prev => [...prev, errorMsg]);
        } finally {
            setIsTyping(false);
        }
    };

    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
    }, [messages]);

    return (
        <div className="flex flex-col h-full max-w-5xl mx-auto md:p-6 w-full">
            <div className="flex-1 bg-slate-900/40 backdrop-blur-sm border border-white/5 md:rounded-3xl flex flex-col overflow-hidden shadow-2xl relative">

                {/* Header */}
                <div className="bg-slate-900/80 p-4 border-b border-white/5 flex justify-between items-center z-10 backdrop-blur-lg">
                    <div className="flex items-center">
                        <div className="w-10 h-10 rounded-full bg-gradient-to-br from-red-600 to-orange-600 flex items-center justify-center mr-3 shadow-lg shadow-red-900/30">
                            <span className="text-xs font-bold text-white">LV.3</span>
                        </div>
                        <div>
                            <h2 className="text-white font-bold text-sm md:text-base">社交演练场 <span className="text-slate-500 font-normal">| Dojo</span></h2>
                            <div className="flex items-center text-xs text-red-400">
                                <span className="w-2 h-2 rounded-full bg-red-500 animate-pulse mr-1.5"></span>
                                当前对手：控制型人格 (Control Freak)
                            </div>
                        </div>
                    </div>
                    <button
                        onClick={() => setMessages([{ id: 1, sender: 'bot', text: '我是模拟的“控制型伴侣”人格。你可以试着向我提出你想周末自己出去玩。看我会怎么回应你。', persona: 'Control Freak' }])}
                        className="p-2.5 bg-white/5 hover:bg-white/10 rounded-full transition-all group"
                        title="重置对话"
                    >
                        <RefreshCw className="w-4 h-4 text-gray-400 group-hover:text-white group-hover:rotate-180 transition-transform duration-500" />
                    </button>
                </div>

                {/* Chat Area */}
                <div className="flex-1 overflow-y-auto p-4 md:p-6 space-y-6 scroll-smooth">
                    {messages.map((msg) => (
                        <div key={msg.id} className={`flex ${msg.sender === 'user' ? 'justify-end' : 'justify-start'} animate-fade-in-up`}>
                            {msg.sender === 'bot' && (
                                <div className="w-8 h-8 rounded-full bg-gradient-to-br from-red-500 to-orange-600 flex-shrink-0 mr-3 mt-1 flex items-center justify-center shadow-lg">
                                    <span className="text-[10px] font-bold text-white">AI</span>
                                </div>
                            )}
                            <div className={`max-w-[85%] md:max-w-[70%] rounded-2xl p-4 text-sm leading-relaxed shadow-lg backdrop-blur-sm ${msg.sender === 'user'
                                ? 'bg-purple-600 text-white rounded-br-none bg-gradient-to-br from-purple-600 to-indigo-600 border border-purple-500/50'
                                : 'bg-slate-800/80 text-gray-200 rounded-bl-none border border-slate-700/50'
                                }`}>
                                {msg.text}
                            </div>
                        </div>
                    ))}
                    {isTyping && (
                        <div className="flex justify-start animate-fade-in-up">
                            <div className="w-8 h-8 rounded-full bg-slate-700 flex-shrink-0 mr-3 mt-1 flex items-center justify-center">
                                <span className="text-[10px] font-bold text-gray-400">...</span>
                            </div>
                            <div className="bg-slate-800/80 text-gray-400 rounded-2xl rounded-bl-none p-4 text-sm border border-slate-700/50 flex items-center">
                                <span className="animate-pulse">对方正在输入...</span>
                            </div>
                        </div>
                    )}
                    <div ref={messagesEndRef} />
                </div>

                {/* Input Area */}
                <div className="p-4 bg-slate-900/80 border-t border-white/5 backdrop-blur-lg">
                    <div className="flex items-center gap-3 max-w-3xl mx-auto">
                        <input
                            type="text"
                            value={input}
                            onChange={(e) => setInput(e.target.value)}
                            onKeyDown={(e) => e.key === 'Enter' && handleSend()}
                            placeholder="试着设立边界，输入你的回应..."
                            className="flex-1 bg-slate-950/50 text-white text-sm rounded-full px-6 py-3.5 focus:outline-none focus:ring-2 focus:ring-purple-500/50 border border-slate-700/50 transition-all placeholder:text-slate-600 shadow-inner"
                        />
                        <button
                            onClick={handleSend}
                            disabled={!input.trim()}
                            className="p-3.5 bg-gradient-to-r from-purple-600 to-indigo-600 rounded-full hover:from-purple-500 hover:to-indigo-500 transition-all shadow-lg shadow-purple-900/30 disabled:opacity-50 disabled:cursor-not-allowed transform active:scale-95"
                        >
                            <Send className="w-5 h-5 text-white" />
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default DojoSimulator;
