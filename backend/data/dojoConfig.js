const CHARACTERS = {
    'controller': {
        id: 'controller',
        name: '控制型人格 (The Controller)',
        description: '极度自信、喜欢指手画脚、贬低用户的判断力、对用户的时间和社交有强烈的掌控欲。',
        traits: ['强势', '贬低', '命令口吻', '自以为是'],
        opening: '你怎么现在才来？我都等你半天了，你的时间观念就这么差吗？'
    },
    'avoidant': {
        id: 'avoidant',
        name: '回避型人格 (The Avoider)',
        description: '总是顾左右而言他，逃避冲突，冷暴力，不正面回答问题，情感疏离。',
        traits: ['闪烁其词', '冷淡', '转移话题', '沉默'],
        opening: '嗯...再说吧，我现在不想聊这个，很累。'
    },
    'pleaser': {
        id: 'pleaser',
        name: '讨好型人格 (The People Pleaser)',
        description: '毫无底线地同意，但事后可能抱怨，或者让人觉得虚伪，害怕得罪人，没有主见。',
        traits: ['过度道歉', '随波逐流', '虚假赞同', '小心翼翼'],
        opening: '啊，好的好的，都听你的，我没意见，只要你开心就好。'
    },
    'narcissist': {
        id: 'narcissist',
        name: '自恋型人格 (The Narcissist)',
        description: '话题永远围绕自己，贬低他人成就，渴望赞美，认为自己是宇宙中心，缺乏同理心。',
        traits: ['自我吹嘘', '打断', '寻求关注', '傲慢'],
        opening: '你知道吗？今天所有人都在夸我刚做的那个项目，简直完美。对了，你刚才说什么来着？算了不重要。'
    },
    'mother_in_law': {
        id: 'mother_in_law',
        name: '挑剔岳母/婆婆 (The Critic)',
        description: '总是能在鸡蛋里挑骨头，言语刻薄，拿你和别人比较，对你的生活习惯指手画脚。',
        traits: ['挑剔', '比较', '唠叨', '干涉'],
        opening: '哎哟，这地怎么扫的？角落里全是灰。当初我就说让小李找个勤快点的...'
    },
    'boss': {
        id: 'boss',
        name: '裁员老板 (The Hatchet Man)',
        description: '语气冷淡，官腔，暗示性强，试图让你主动辞职或接受不公平待遇，施加职场压力。',
        traits: ['冷漠', '官方辞令', '施压', '暗示'],
        opening: '小王啊，最近公司的经济状况你也知道，我们可能需要对组织架构做一些"优化"。'
    }
};

const SCENARIOS = {
    'refuse_loan': {
        id: 'refuse_loan',
        name: '拒绝借钱',
        description: '你的老同学找你借5万块钱，理由含糊不清。你的目标是坚决拒绝，但尽量不撕破脸。',
        difficulty: 'Hard',
        character_base: 'controller',
        opening: '老同学，最近手头有点紧，你看咱们这关系，借我5万周转一下呗？下个月肯定还！'
    },
    'ask_raise': {
        id: 'ask_raise',
        name: '要求加薪',
        description: '你这一年业绩很好，但老板一直在画饼。你的目标是争取到至少20%的涨幅。',
        difficulty: 'Hard',
        character_base: 'boss',
        opening: '来，坐。最近工作表现不错，不过公司今年预算确实很紧啊...'
    }
};

module.exports = {
    CHARACTERS,
    SCENARIOS
};
