/* Vue 局部挂载：筛选、复选框、分页和统计均由同一状态驱动。 */
(() => {
  'use strict';
  const root = document.getElementById('article-manager');
  if (!root) return;
  if (!window.Vue) { root.removeAttribute('v-cloak'); root.textContent = '前端资源加载失败，请检查 vendor 目录后刷新。'; return; }
  const blank = () => ({keyword:'', categoryId:'', tagId:'', status:''});
  const base = root.dataset.base, home = root.dataset.home, csrf = root.dataset.csrf;
  const {createApp} = Vue;
  async function json(url, options={}) {
    const res = await fetch(url,{credentials:'same-origin',cache:'no-store',...options});
    if (res.redirected) { window.location.assign(home+'login'); throw new Error('登录状态已失效，请重新登录'); }
    const type=res.headers.get('content-type')||'';
    if (!type.includes('application/json')) {
      if (res.status===403) throw new Error('权限不足或表单令牌已失效，请刷新页面');
      throw new Error('服务器响应异常（HTTP '+res.status+'）');
    }
    const data=await res.json();
    if (!res.ok) throw new Error(data.message||('请求失败（HTTP '+res.status+'）'));
    return data;
  }
  createApp({
    data:()=>({base,home,isAdmin:root.dataset.role==='ADMIN',filters:blank(),applied:blank(),rows:[],categories:[],tags:[],selected:[],stats:{total:'—',published:'—',drafts:'—',views:'—'},total:0,page:1,size:5,pages:1,sort:'updated',direction:'desc',busy:false,error:'',message:''}),
    computed:{allSelected(){return this.rows.length>0 && this.rows.every(a=>this.selected.includes(a.id));},canUnpublish(){return this.selected.length>0&&this.selected.every(id=>this.rows.some(a=>a.id===id&&a.status==='PUBLISHED'));}},
    mounted(){this.load(1);},
    methods:{
      async fetchPage(page){
        const p=new URLSearchParams({page:String(page),size:String(this.size),sort:this.sort,direction:this.direction});
        for(const [k,v] of Object.entries(this.applied)) if(String(v).trim()) p.set(k,String(v).trim());
        const data=await json(base+'/articles/api?'+p.toString());
        this.rows=data.rows; this.total=data.total; this.page=data.page; this.pages=data.pages; this.stats=data.stats; this.categories=data.categories; this.tags=data.tags; this.selected=[];
      },
      async load(page=1){
        if(this.busy)return; this.busy=true; this.error='';this.message='';this.selected=[];
        try{await this.fetchPage(page);}catch(e){this.error=e.message;this.rows=[];this.total=0;this.page=1;this.pages=1;}finally{this.busy=false;}
      },
      search(){if(this.busy)return;this.applied={...this.filters};this.load(1);},
      reset(){if(this.busy)return;this.filters=blank();this.applied=blank();this.sort='updated';this.direction='desc';this.load(1);},
      changeSort(key){if(this.busy)return;if(this.sort===key)this.direction=this.direction==='asc'?'desc':'asc';else{this.sort=key;this.direction=key==='title'?'asc':'desc';}this.load(1);},
      sortMark(key){return this.sort===key?(this.direction==='asc'?'↑':'↓'):'↕';},
      toggleAll(e){this.selected=e.target.checked?this.rows.map(a=>a.id):[];},
      formatDate(value){return value?String(value).replace('T',' ').slice(0,16):'—';},
      async batch(action, ids=this.selected){
        if(this.busy||!ids.length)return;
        const chosen=[...ids];
        const question=action==='delete'?'将 '+chosen.length+' 篇文章移入回收站？可在回收站恢复为草稿。':'将 '+chosen.length+' 篇文章下架为草稿？';
        if(!window.confirm(question))return;
        this.busy=true;this.error='';this.message='';
        try{
          const body=new URLSearchParams({action,_csrf:csrf});chosen.forEach(id=>body.append('ids',String(id)));
          const result=await json(base+'/articles/api/batch',{method:'POST',body});
          this.selected=[];this.message=result.message;
          try{await this.fetchPage(this.page);}catch(e){this.error='操作已成功，但刷新失败：'+e.message;this.rows=[];}
        }catch(e){this.error=e.message;}
        finally{this.busy=false;}
      }
    }
  }).mount(root);
})();
