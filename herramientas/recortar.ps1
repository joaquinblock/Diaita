param([string]$Entrada,[string]$Salida,[int]$Ancho=800,[int]$Umbral=22,[switch]$Sombra)
Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition @"
using System; using System.Drawing; using System.Drawing.Imaging; using System.Runtime.InteropServices;
public static class Recorte {
  const int RAYOS=1440;
  static byte[] px; static int stride,w,h;
  // El fondo y la sombra son cálidos (R-B alto); el borde del plato es blanco neutro.
  public static int UMBRAL=22; public static bool CON_SOMBRA=false;
  static bool Neutro(int x,int y){int i=y*stride+x*4;return px[i+2]-px[i]<UMBRAL;}
  // Recorre el rayo desde afuera hacia el centro y devuelve el radio del primer tramo neutro sostenido.
  static double Borde(double cx,double cy,double ang,double rMax){
    int seguidos=0;
    for(double r=rMax;r>10;r-=0.5){int x=(int)(cx+r*Math.Cos(ang)),y=(int)(cy+r*Math.Sin(ang));
      if(x<0||y<0||x>=w||y>=h){seguidos=0;continue;}
      if(Neutro(x,y)){if(++seguidos>=6)return r+3*0.5;}else seguidos=0;}
    return 0;}
  public static Bitmap SacarFondo(Bitmap src){
    w=src.Width;h=src.Height;var bmp=new Bitmap(w,h,PixelFormat.Format32bppArgb);
    using(var g=Graphics.FromImage(bmp))g.DrawImage(src,0,0,w,h);
    var d=bmp.LockBits(new Rectangle(0,0,w,h),ImageLockMode.ReadWrite,PixelFormat.Format32bppArgb);
    stride=d.Stride;px=new byte[stride*h];Marshal.Copy(d.Scan0,px,0,px.Length);
    double cx=w/2.0,cy=h/2.0,rMax=Math.Sqrt(w*w+h*h)/2;var radio=new double[RAYOS];
    for(int vuelta=0;vuelta<3;vuelta++){double sx=0,sy=0;
      for(int k=0;k<RAYOS;k++){double a=2*Math.PI*k/RAYOS;radio[k]=Borde(cx,cy,a,rMax);sx+=cx+radio[k]*Math.Cos(a);sy+=cy+radio[k]*Math.Sin(a);}
      cx=sx/RAYOS;cy=sy/RAYOS;}
    // Mediana móvil para borrar picos de ruido
    var suave=new double[RAYOS];var ventana=new double[15];
    for(int k=0;k<RAYOS;k++){for(int j=0;j<15;j++)ventana[j]=radio[(k+j-7+RAYOS)%RAYOS];Array.Sort(ventana);suave[k]=ventana[7]-1.5;}
    // Luminancia del fondo: promedio de las cuatro esquinas
    double fondoL=0;foreach(var p in new[]{new[]{5,5},new[]{w-6,5},new[]{5,h-6},new[]{w-6,h-6}}){int i=p[1]*stride+p[0]*4;fondoL+=(px[i]+px[i+1]+px[i+2])/3.0/4;}
    // Sombra: se modela como un marrón oscuro semitransparente sobre el fondo, así se ve igual sobre la crema de la app
    double[] S={25,40,60};double sombraL=(S[0]+S[1]+S[2])/3;
    for(int y=0;y<h;y++)for(int x=0;x<w;x++){double dx=x-cx,dy=y-cy,r=Math.Sqrt(dx*dx+dy*dy);
      double a=Math.Atan2(dy,dx);if(a<0)a+=2*Math.PI;double f=a/(2*Math.PI)*RAYOS;int k0=(int)f%RAYOS,k1=(k0+1)%RAYOS;double t=f-Math.Floor(f);
      double borde=suave[k0]*(1-t)+suave[k1]*t;double alfa=Math.Max(0,Math.Min(1,borde-r+0.5));int i=y*stride+x*4;
      double aS=0;
      if(CON_SOMBRA&&alfa<1){double L=(px[i]+px[i+1]+px[i+2])/3.0;double oscuro=fondoL-L;if(oscuro>4)aS=Math.Min(.6,(oscuro-4)/(fondoL-sombraL));}
      double A=alfa+aS*(1-alfa);
      if(A>0&&alfa<1)for(int c=0;c<3;c++)px[i+c]=(byte)Math.Round((px[i+c]*alfa+S[c]*aS*(1-alfa))/A);
      px[i+3]=(byte)(A*255);}
    Marshal.Copy(px,0,d.Scan0,px.Length);bmp.UnlockBits(d);
    double m=Max(suave)+(CON_SOMBRA?90:2);
    Caja=Rectangle.FromLTRB((int)Math.Max(0,cx-m),(int)Math.Max(0,cy-m),(int)Math.Min(w,cx+m),(int)Math.Min(h,cy+m));
    return bmp;}
  static double Max(double[] v){double m=0;foreach(var x in v)if(x>m)m=x;return m;}
  public static Rectangle Caja;
}
"@
[Recorte]::UMBRAL=$Umbral; [Recorte]::CON_SOMBRA=[bool]$Sombra
$src=[System.Drawing.Bitmap]::FromFile($Entrada)
$sin=[Recorte]::SacarFondo($src)
$caja=[Recorte]::Caja
$alto=[int]($caja.Height*$Ancho/$caja.Width)
$out=New-Object System.Drawing.Bitmap($Ancho,$alto,[System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g=[System.Drawing.Graphics]::FromImage($out)
$g.InterpolationMode=[System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g.DrawImage($sin,(New-Object System.Drawing.Rectangle(0,0,$Ancho,$alto)),$caja,[System.Drawing.GraphicsUnit]::Pixel)
$out.Save($Salida,[System.Drawing.Imaging.ImageFormat]::Png)
"$Salida  $Ancho x $alto  (recorte $($caja.Width)x$($caja.Height))"
