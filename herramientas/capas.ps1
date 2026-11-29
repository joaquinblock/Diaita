param([string]$Entrada,[string]$Salida,[switch]$Base,[double]$Rim=0.92,[int]$Cierre=7,[int]$Lado=1000,[int]$Umbral=20,[double]$Croma=16,[double]$Textura=14,[switch]$Mascara)
Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition @"
using System; using System.Drawing; using System.Drawing.Imaging; using System.Runtime.InteropServices; using System.Collections.Generic;
public static class Capa {
  const int RAYOS=1440;
  static byte[] px; static int stride,w,h;
  public static int UMBRAL=20; public static double CROMA=16, TEXTURA=14, RIM=0.92; public static int CIERRE=7; public static bool MASCARA=false;
  public static double CX,CY,R;
  // El fondo es más cálido y más claro que la loza: la medida suma las dos cosas
  static double LOZA_L=0;
  static double Medida(int i){return (px[i+2]-px[i])+Math.Max(0,(px[i]+px[i+1]+px[i+2])/3.0-LOZA_L);}
  static bool Neutro(int x,int y){return Medida(y*stride+x*4)<UMBRAL;}
  static double Borde(double cx,double cy,double ang,double rMax){
    int seguidos=0;
    for(double r=rMax;r>10;r-=0.5){int x=(int)(cx+r*Math.Cos(ang)),y=(int)(cy+r*Math.Sin(ang));
      if(x<0||y<0||x>=w||y>=h){seguidos=0;continue;}
      if(Neutro(x,y)){if(++seguidos>=12)return r+6*0.5;}else seguidos=0;}
    return 0;}
  static double[] borde=new double[RAYOS];
  static void CalibrarLoza(double cx,double cy,double rMax){
    // Loza: el cuarto menos cálido de los píxeles del centro (la comida es más cálida o más saturada)
    var v=new List<int>();var dentro=0.3*Math.Min(w,h);
    for(int y=(int)(cy-dentro);y<cy+dentro;y+=4)for(int x=(int)(cx-dentro);x<cx+dentro;x+=4){int i=y*stride+x*4;v.Add(((px[i+2]-px[i])<<8)|(int)((px[i]+px[i+1]+px[i+2])/3));}
    v.Sort();var cuarto=v.GetRange(0,v.Count/4);var ls=new List<int>();foreach(var c in cuarto)ls.Add(c&255);ls.Sort();
    LOZA_L=ls[ls.Count/2];double mLoza=cuarto[cuarto.Count/2]>>8;
    var f=new List<double>();for(int k=0;k<720;k++){double a=2*Math.PI*k/720;int x=(int)(cx+rMax*Math.Cos(a)),y=(int)(cy+rMax*Math.Sin(a));
      if(x<0||y<0||x>=w||y>=h)continue;f.Add(Medida(y*stride+x*4));}
    f.Sort();UMBRAL=(int)((mLoza+f[f.Count/2])/2);}
  static void DetectarPlato(){
    // Las esquinas tienen viñeta casi blanca: los rayos arrancan cerca del plato, no en las esquinas
    double cx=w/2.0,cy=h/2.0,rMax=0.43*Math.Min(w,h);var radio=new double[RAYOS];
    CalibrarLoza(cx,cy,rMax);
    for(int vuelta=0;vuelta<4;vuelta++){double sx=0,sy=0;
      for(int k=0;k<RAYOS;k++){double a=2*Math.PI*k/RAYOS;radio[k]=Borde(cx,cy,a,rMax);sx+=cx+radio[k]*Math.Cos(a);sy+=cy+radio[k]*Math.Sin(a);}
      cx=sx/RAYOS;cy=sy/RAYOS;}
    var ventana=new double[15];
    for(int k=0;k<RAYOS;k++){for(int j=0;j<15;j++)ventana[j]=radio[(k+j-7+RAYOS)%RAYOS];Array.Sort(ventana);borde[k]=ventana[7]-1.5;}
    var orden=(double[])borde.Clone();Array.Sort(orden);
    CX=cx;CY=cy;R=orden[RAYOS/2];}
  static double BordeEn(double dx,double dy){
    double a=Math.Atan2(dy,dx);if(a<0)a+=2*Math.PI;double f=a/(2*Math.PI)*RAYOS;int k0=(int)f%RAYOS,k1=(k0+1)%RAYOS;double t=f-Math.Floor(f);
    return borde[k0]*(1-t)+borde[k1]*t;}
  static void Cargar(Bitmap src){
    w=src.Width;h=src.Height;
    var bmp=new Bitmap(w,h,PixelFormat.Format32bppArgb);using(var g=Graphics.FromImage(bmp))g.DrawImage(src,0,0,w,h);
    var d=bmp.LockBits(new Rectangle(0,0,w,h),ImageLockMode.ReadOnly,PixelFormat.Format32bppArgb);
    stride=d.Stride;px=new byte[stride*h];Marshal.Copy(d.Scan0,px,0,px.Length);bmp.UnlockBits(d);bmp.Dispose();}
  static Bitmap Volcar(byte[] o){
    var bmp=new Bitmap(w,h,PixelFormat.Format32bppArgb);
    var d=bmp.LockBits(new Rectangle(0,0,w,h),ImageLockMode.WriteOnly,PixelFormat.Format32bppArgb);
    Marshal.Copy(o,0,d.Scan0,o.Length);bmp.UnlockBits(d);return bmp;}
  static double Lum(int i){return (px[i]+px[i+1]+px[i+2])/3.0;}
  // Sombra: marrón oscuro semitransparente (orden BGR), igual que en las fotos del desayuno
  static readonly double[] S={25,40,60};
  static void PonerSombra(byte[] o,int i,double aS){
    o[i]=(byte)S[0];o[i+1]=(byte)S[1];o[i+2]=(byte)S[2];o[i+3]=(byte)(Math.Max(0,Math.Min(1,aS))*255);}

  // Plato vacío: el plato entero y su sombra sobre el fondo
  public static Bitmap Base(Bitmap src){
    Cargar(src);DetectarPlato();var o=new byte[px.Length];
    double fondoL=0;foreach(var p in new[]{new[]{5,5},new[]{w-6,5},new[]{5,h-6},new[]{w-6,h-6}})fondoL+=Lum(p[1]*stride+p[0]*4)/4;
    double sombraL=(S[0]+S[1]+S[2])/3;
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=y*stride+x*4;double dx=x-CX,dy=y-CY,r=Math.Sqrt(dx*dx+dy*dy);
      double alfa=Math.Max(0,Math.Min(1,BordeEn(dx,dy)-r+0.5));
      double aS=0;if(alfa<1){double oscuro=fondoL-Lum(i);if(oscuro>4)aS=Math.Min(.6,(oscuro-4)/(fondoL-sombraL));}
      double A=alfa+aS*(1-alfa);
      for(int c=0;c<3;c++)o[i+c]=A>0?(byte)Math.Round((px[i+c]*alfa+S[c]*aS*(1-alfa))/A):(byte)0;
      o[i+3]=(byte)(A*255);}
    return Volcar(o);}

  // Comida: solo lo que hay sobre el plato (lo que no es loza) y la sombra que proyecta
  public static Bitmap Comida(Bitmap src){
    Cargar(src);DetectarPlato();
    // Color de referencia de la loza: mediana de cada canal dentro del plato
    var lB=new List<int>();var lG=new List<int>();var lR=new List<int>();
    for(int y=0;y<h;y+=3)for(int x=0;x<w;x+=3){double dx=x-CX,dy=y-CY;if(Math.Sqrt(dx*dx+dy*dy)<0.85*R){int i=y*stride+x*4;lB.Add(px[i]);lG.Add(px[i+1]);lR.Add(px[i+2]);}}
    lB.Sort();lG.Sort();lR.Sort();double rB=lB[lB.Count/2],rG=lG[lG.Count/2],rR=lR[lR.Count/2];double refL=(rB+rG+rR)/3;
    // Textura: diferencia absoluta con los vecinos, promediada en una ventana
    var tex=new float[w*h];
    for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){int i=y*stride+x*4;double L=Lum(i);
      tex[y*w+x]=(float)((Math.Abs(L-Lum(i+4))+Math.Abs(L-Lum(i-4))+Math.Abs(L-Lum(i+stride))+Math.Abs(L-Lum(i-stride)))/4);}
    tex=Promediar(tex,4);
    var m=new bool[w*h];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){double dx=x-CX,dy=y-CY,r=Math.Sqrt(dx*dx+dy*dy);double b=BordeEn(dx,dy);if(r>RIM*b)continue;
      int i=y*stride+x*4;double B=px[i],G=px[i+1],Rr=px[i+2];
      double dRB=(Rr-B)-(rR-rB),dGB=(G-B)-(rG-rB),dRG=(Rr-G)-(rR-rG);
      double croma=Math.Sqrt((dRB*dRB+dGB*dGB+dRG*dRG)/2);
      bool comida=croma>CROMA||(refL-(B+G+Rr)/3)>90||(tex[y*w+x]>TEXTURA&&r<0.9*R);
      m[y*w+x]=comida;}
    m=Cerrar(m,CIERRE);m=QuitarChicos(m,(int)(0.002*Math.PI*R*R));m=LlenarHuecos(m);
    var dist=Distancia(m);
    var o=new byte[px.Length];double sombraL=(S[0]+S[1]+S[2])/3;double alcance=0.07*R;
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){int i=y*stride+x*4;int k=y*w+x;double dx=x-CX,dy=y-CY,r=Math.Sqrt(dx*dx+dy*dy);
      if(MASCARA){byte v=(byte)(m[k]?255:0);o[i]=o[i+1]=o[i+2]=v;o[i+3]=255;continue;}
      if(m[k]){o[i]=px[i];o[i+1]=px[i+1];o[i+2]=px[i+2];o[i+3]=255;continue;}
      double dd=dist[k];if(dd>alcance||r>RIM*BordeEn(dx,dy))continue;
      double oscuro=refL-Lum(i);if(oscuro<5)continue;
      double aS=Math.Min(.55,(oscuro-5)/(refL-sombraL))*(1-dd/alcance);
      // Borde suave de un píxel entre la comida y la sombra
      if(dd<=1.5){double t=1-dd/1.5;double A=t+aS*(1-t);for(int c=0;c<3;c++)o[i+c]=(byte)Math.Round((px[i+c]*t+S[c]*aS*(1-t))/A);o[i+3]=(byte)(A*255);continue;}
      PonerSombra(o,i,aS);}
    return Volcar(o);}

  static float[] Promediar(float[] v,int rad){
    var t=new float[w*h];var o=new float[w*h];
    for(int y=0;y<h;y++){double s=0;for(int x=-rad;x<w;x++){if(x+rad<w)s+=v[y*w+x+rad];if(x-rad-1>=0)s-=v[y*w+x-rad-1];if(x>=0)t[y*w+x]=(float)(s/(2*rad+1));}}
    for(int x=0;x<w;x++){double s=0;for(int y=-rad;y<h;y++){if(y+rad<h)s+=t[(y+rad)*w+x];if(y-rad-1>=0)s-=t[(y-rad-1)*w+x];if(y>=0)o[y*w+x]=(float)(s/(2*rad+1));}}
    return o;}
  static float[] Distancia(bool[] m){
    // Distancia aproximada (chamfer 3-4) a la comida, en píxeles
    var d=new float[w*h];for(int k=0;k<w*h;k++)d[k]=m[k]?0:1e9f;
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){int k=y*w+x;float v=d[k];
      if(x>0)v=Math.Min(v,d[k-1]+1);if(y>0){v=Math.Min(v,d[k-w]+1);if(x>0)v=Math.Min(v,d[k-w-1]+1.414f);if(x<w-1)v=Math.Min(v,d[k-w+1]+1.414f);}d[k]=v;}
    for(int y=h-1;y>=0;y--)for(int x=w-1;x>=0;x--){int k=y*w+x;float v=d[k];
      if(x<w-1)v=Math.Min(v,d[k+1]+1);if(y<h-1){v=Math.Min(v,d[k+w]+1);if(x<w-1)v=Math.Min(v,d[k+w+1]+1.414f);if(x>0)v=Math.Min(v,d[k+w-1]+1.414f);}d[k]=v;}
    return d;}
  static bool[] Cerrar(bool[] m,int rad){
    var d=Distancia(m);var dil=new bool[w*h];for(int k=0;k<w*h;k++)dil[k]=d[k]<=rad;
    var inv=new bool[w*h];for(int k=0;k<w*h;k++)inv[k]=!dil[k];
    var d2=Distancia(inv);var o=new bool[w*h];for(int k=0;k<w*h;k++)o[k]=d2[k]>rad;return o;}
  static bool[] QuitarChicos(bool[] m,int minimo){
    var o=new bool[w*h];var visto=new bool[w*h];var pila=new Stack<int>();var comp=new List<int>();
    for(int s=0;s<w*h;s++){if(!m[s]||visto[s])continue;comp.Clear();pila.Push(s);visto[s]=true;
      while(pila.Count>0){int k=pila.Pop();comp.Add(k);int x=k%w,y=k/w;
        if(x>0&&m[k-1]&&!visto[k-1]){visto[k-1]=true;pila.Push(k-1);}if(x<w-1&&m[k+1]&&!visto[k+1]){visto[k+1]=true;pila.Push(k+1);}
        if(y>0&&m[k-w]&&!visto[k-w]){visto[k-w]=true;pila.Push(k-w);}if(y<h-1&&m[k+w]&&!visto[k+w]){visto[k+w]=true;pila.Push(k+w);}}
      if(comp.Count>=minimo)foreach(var k in comp)o[k]=true;}
    return o;}
  static bool[] LlenarHuecos(bool[] m){
    // Todo lo que no es comida y no se conecta con el borde de la imagen es un hueco
    var afuera=new bool[w*h];var pila=new Stack<int>();
    for(int x=0;x<w;x++){pila.Push(x);pila.Push((h-1)*w+x);}for(int y=0;y<h;y++){pila.Push(y*w);pila.Push(y*w+w-1);}
    while(pila.Count>0){int k=pila.Pop();if(afuera[k]||m[k])continue;afuera[k]=true;int x=k%w,y=k/w;
      if(x>0)pila.Push(k-1);if(x<w-1)pila.Push(k+1);if(y>0)pila.Push(k-w);if(y<h-1)pila.Push(k+w);}
    var o=new bool[w*h];for(int k=0;k<w*h;k++)o[k]=!afuera[k];return o;}
}
"@
[Capa]::RIM=$Rim;[Capa]::CIERRE=$Cierre;[Capa]::CROMA=$Croma;[Capa]::TEXTURA=$Textura;[Capa]::MASCARA=[bool]$Mascara
$src=[System.Drawing.Bitmap]::FromFile($Entrada)
$capa= if($Base){[Capa]::Base($src)}else{[Capa]::Comida($src)}
# Todas las capas comparten el lienzo: plato centrado y con radio = 40 % del lado
$escala=[Capa]::R/(0.4*$Lado)
$caja=New-Object System.Drawing.RectangleF(([Capa]::CX-$Lado/2*$escala),([Capa]::CY-$Lado/2*$escala),($Lado*$escala),($Lado*$escala))
$out=New-Object System.Drawing.Bitmap($Lado,$Lado,[System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g=[System.Drawing.Graphics]::FromImage($out)
$g.InterpolationMode=[System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.PixelOffsetMode=[System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
$g.DrawImage($capa,(New-Object System.Drawing.RectangleF(0,0,$Lado,$Lado)),$caja,[System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()
$out.Save($Salida,[System.Drawing.Imaging.ImageFormat]::Png)
"{0}  centro=({1:N0},{2:N0}) R={3:N0} umbral={4}" -f (Split-Path $Salida -Leaf),[Capa]::CX,[Capa]::CY,[Capa]::R,[Capa]::UMBRAL
