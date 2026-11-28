import axios from 'axios';
export const api=axios.create({baseURL:'/api/v1'});
api.interceptors.request.use(c=>{const org=localStorage.getItem('tm-org');if(org)c.headers['X-Organization-Id']=org;return c;});
