package mp3;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.datatype.Artwork;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;

public class M3UListApp {

	static Logger logger = Logger.getLogger("mp3.M3UListApp");
	static String lrclibAdres = "https://lrclib.net", contentLRC, resimDosyaAdi;
	static Boolean sozAdresiAcik = null;
	static Gson gson = new Gson();
	static File resimDosya = null;
	static Logger JAUDIOTAGGER_LOGGER = Logger.getLogger("org.jaudiotagger");
	static Logger MPATRIC_LOGGER = Logger.getLogger("com.mpatric.mp3agic");

	public static void main(String[] args) {

		File[] roots = File.listRoots();
		String rootStr = "";
		for (int i = 0; i < roots.length; i++) {
			File root = new File(roots[i] + "Data\\");
			if (root.exists())
				rootStr = root.getPath();

		}
		System.setProperty("https.protocols", "TLSv1.2");
		System.setProperty("jdk.tls.client.protocols", "TLSv1.2");
		MPATRIC_LOGGER.setLevel(Level.OFF);
		JAUDIOTAGGER_LOGGER.setLevel(Level.OFF);
		final JFrame myFrame = new JFrame();
		myFrame.setLayout(null);
		myFrame.setTitle("Mp3 Liste Kontrol");
		myFrame.setSize(850, 650);
		myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		myFrame.setLocationRelativeTo(null);
		final JFileChooser chooser = new JFileChooser(rootStr);
		final JButton btn = new JButton("Çalma Listesi seç");
		final JFileChooser chooser1 = new JFileChooser(rootStr);
		final JButton btn1 = new JButton("Mp3 Klasör kontrol");
		final JCheckBox dosyaKontrol = new JCheckBox();
		final JLabel baslik = new JLabel("Dosya Kontrol");
		final JTextArea textArea = new JTextArea();
		final JScrollPane scrollPane = new JScrollPane(textArea);

		baslik.setBounds(100, 50, 150, 40);
		dosyaKontrol.setBounds(300, 50, 40, 40);
		scrollPane.setBounds(100, 100, 650, 400);
		btn.setBounds(100, 20, 200, 40);
		btn1.setBounds(350, 20, 200, 40);
		textArea.setBounds(100, 150, 400, 400);
		chooser1.setBounds(100, 150, 400, 400);
		chooser.setBounds(100, 150, 400, 400);
		scrollPane.setVisible(true);
		myFrame.setTitle("Mp3 Liste Kontrol");
		myFrame.setSize(800, 600);
		chooser.setDialogTitle("Dosya Seç");
		chooser.setMultiSelectionEnabled(false);
		chooser.setFileFilter(new FileNameExtensionFilter("MP3 List Dosya", "m3u8"));
		chooser.setLocale(Util.TR_LOCALE);
		chooser.setApproveButtonText("Seç");
		chooser1.setDialogTitle("Klasör Seç");
		chooser1.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		chooser1.setApproveButtonText("Klasör Seç");

		Container cp = myFrame.getContentPane();
		cp.add(baslik);
		cp.add(dosyaKontrol);
		cp.add(btn);
		cp.add(btn1);
		cp.add(chooser);
		cp.add(chooser1);
		cp.add(scrollPane);

		textArea.setEditable(false);
		chooser1.setVisible(false);
		chooser.setVisible(false);
		myFrame.setVisible(true);
		textArea.setVisible(false);
		textArea.setEditable(false);
		btn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				textArea.setVisible(false);
				textArea.setText("");
				btn.setVisible(false);
				chooser.setSelectedFile(null);
				chooser.setSelectedFiles(null);
				chooser.setVisible(true);
			}
		});

		btn1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				btn1.setVisible(false);
				chooser1.setSelectedFile(null);
				textArea.setVisible(false);
				textArea.setText("");
				chooser1.setVisible(true);
			}
		});
		chooser1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String actionCommand = e.getActionCommand();
				StringBuffer sb = new StringBuffer();
				chooser1.setVisible(false);
				if (actionCommand.equals(JFileChooser.APPROVE_SELECTION)) {
					System.setProperty("https.protocols", "TLSv1.2,TLSv1.1,TLSv1");
					try {
						SSLImport.getCertificateInputStream(lrclibAdres);

					} catch (Exception e1) {
						sozAdresiAcik = false;
					}

					File file = chooser1.getSelectedFile();
					mp3KontrolEt(file, sb);
					if (sb.length() > 0) {
						textArea.setText(sb.toString());
						textArea.setVisible(true);
					}
				}
				sb = null;

				btn1.setVisible(true);
			}
		});
		chooser.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String actionCommand = e.getActionCommand();
				chooser.setVisible(false);

				if (actionCommand.equals(JFileChooser.APPROVE_SELECTION)) {
					StringBuffer sb = new StringBuffer();
					File file = chooser.getSelectedFile();
					List<String> listDosya = null;
					try {
						listDosya = Util.getStringListFromFile(file);
					} catch (Exception e2) {
						e2.printStackTrace();
					}

					String ilkSatir = null;
					List<Liste> listOrj = new ArrayList<Liste>();
					Liste listeIlk = null;
					List<String> list = new ArrayList<>();
					int index = listDosya.size();
					String klasor = file.getParentFile().getPath();
					boolean yazildi = false, duzgunBasladi = false;
					String baslik = null;
					for (Iterator iterator = listDosya.iterator(); iterator.hasNext();) {
						String satir = (String) iterator.next();
						if (list.contains(satir))
							continue;
						String line = Util.getUTF8String(satir);
						if (ilkSatir != null) {
							File mp3File = null;
							if (line.startsWith("#EXTINF:")) {
								duzgunBasladi = true;
								yazildi = false;
								baslik = line;

							} else if (yazildi == false && baslik != null) {
								if (line.indexOf("xxxxssd") > 0)
									klasor = file.getParentFile().getPath();
								String gercekStr = line;
								if (line.startsWith(".")) {
									gercekStr = klasor + line.substring(1);
									mp3File = new File(gercekStr);
								} else
									mp3File = new File(line);
								if (mp3File.exists()) {

									if (dosyaKontrol.isSelected() == false) {
										list.add(baslik);
										listeIlk = new Liste(baslik, null);
										listOrj.add(listeIlk);
										listeIlk.setValue(line);
										yazildi = true;
									} else {
										Tag tag = null;
										String mp3Adi = mp3File.getName();
										mp3Adi = mp3Adi.substring(0, mp3Adi.lastIndexOf("."));
										String dosyaAdi = null;
										try {
											AudioFile audioFile = AudioFileIO.read(mp3File);
											tag = audioFile.getTag();
											if (tag != null) {
												String sarkiAdi = tag.getFirst(FieldKey.TITLE);
												String sanatci = tag.getFirst(FieldKey.ARTIST);
												// String album =
												// tag.getFirst(FieldKey.ALBUM);
												// String yil =
												// tag.getFirst(FieldKey.YEAR);
												// String janr =
												// tag.getFirst(FieldKey.GENRE);
												dosyaAdi = sanatci + " - " + sarkiAdi;
											}
										} catch (Exception e1) {
											e1.printStackTrace();
										}

										if (tag == null) {
											int sonKarakter1 = line.lastIndexOf("/"), sonKarakter2 = line.lastIndexOf("\\");
											if (sonKarakter1 > 0 || sonKarakter2 > 0) {
												int dosyaIndex = sonKarakter2 > sonKarakter1 ? sonKarakter2 : sonKarakter1;
												dosyaAdi = line.substring(dosyaIndex + 1);
												dosyaAdi = dosyaAdi.substring(0, dosyaAdi.indexOf(".")).trim();
											}
										}
										if (dosyaAdi != null) {
											if (mp3Adi.trim().equals(dosyaAdi.trim())) {
												Liste liste = new Liste("#EXTINF:" + (++index) + "," + dosyaAdi.trim(), line);
												listOrj.add(liste);
												yazildi = true;
											} else {
												sb.append(dosyaAdi + " -> " + mp3File.getAbsolutePath());

											}

										}
									}
								} else
									sb.append(gercekStr + " dosya yok!\n");
							}

						} else
							ilkSatir = line;

					}
					if (sb.length() > 0) {
						textArea.setText(sb.toString());
						textArea.setVisible(true);
					}
					sb = null;
					list = null;
					int orjFak = 0;
					LinkedHashMap<String, List<Integer>> map = new LinkedHashMap<String, List<Integer>>();
					int maxAdet = 0;
					if (listOrj != null) {
						TreeMap<Integer, String> solistMap = new TreeMap<Integer, String>();
						boolean devam = true;
						int islemAdet = 0;
						while (devam) {
							++islemAdet;
							boolean degisti = false, farkVar = false;
							try {
								map.clear();
								solistMap.clear();
								int sira = 0;
								maxAdet = 0;

								System.out.println("işlem Adet : " + islemAdet + " " + new Date() + "\n");

								for (Liste liste : listOrj) {
									liste.setNumValue(sira);
									String line = (String) liste.getId();
									String str = line.substring(line.indexOf(",") + 1);
									int endIndex = str.indexOf("-");
									if (endIndex > 0) {
										String solist = str.substring(0, endIndex).trim();
										solistMap.put(sira, solist);
										List<Integer> siralar = map.containsKey(solist) ? map.get(solist) : new ArrayList<Integer>();
										if (siralar.isEmpty())
											map.put(solist, siralar);
										siralar.add(sira);

										if (siralar.size() > maxAdet)
											maxAdet = siralar.size();
									}

									++sira;
								}

								int solistKok2 = (int) Math.sqrt((double) map.size()), parcaKok2 = (int) Math.sqrt((double) listOrj.size());
								if (orjFak <= 0) {
									if (orjFak < solistKok2)
										orjFak = solistKok2;
									if (orjFak < parcaKok2)
										orjFak = parcaKok2;

								}

								int toplamSarkiAdet = listOrj.size();
								for (String key : map.keySet()) {
									List<Integer> solistSarkiSirasi = map.get(key);
									int solistSarkiAdet = solistSarkiSirasi.size();
									if (solistSarkiAdet > 1) {
										boolean guncellendi = false;
										int oncekiYarimFark = -1;
										int siraFark = orjFak;
										Double bolum = (double) toplamSarkiAdet / (solistSarkiAdet);
										if (bolum > orjFak) {
											siraFark = (int) Math.sqrt(bolum * 2);
											// siraFark = (int) (bolum * 0.5d);
										}

										if (islemAdet < 2)
											System.out.println(islemAdet + ". " + key + " " + solistSarkiSirasi.toString() + " : " + siraFark);
										for (int i = 1; i < solistSarkiAdet; i++) {
											int simdikiSira = solistSarkiSirasi.get(i), oncekiSira = solistSarkiSirasi.get(i - 1);
											int fark = (simdikiSira - oncekiSira);
											boolean yenidenSirala = false;
											if (fark < siraFark) {
												int indis = i;
												if (siraFark < oncekiYarimFark) {
													simdikiSira = oncekiSira;
													fark = oncekiYarimFark;
													indis = i - 1;
												}
												Liste listeSimdi = listOrj.get(simdikiSira);
												int startIndex = simdikiSira + ((siraFark - fark));
												if (solistMap.containsKey(startIndex)) {
													String solistSonraki = solistMap.get(startIndex), solist = solistMap.get(simdikiSira);
													if (solistSonraki.equals(solist)) {
														int sonrakiIndis = solistSarkiSirasi.get(solistSarkiAdet - 1) + siraFark;
														if (solistMap.containsKey(sonrakiIndis)) {
															startIndex = sonrakiIndis;
															solistSonraki = solistMap.get(startIndex);
														}
													}
													if (!solistSonraki.equals(solist)) {
														guncellendi = true;
														Liste listeStart = listOrj.get(startIndex);
														listOrj.set(startIndex, listeSimdi);
														listOrj.set(simdikiSira, listeStart);
														solistMap.put(startIndex, solist);
														solistMap.put(simdikiSira, solistSonraki);
														degisti = true;
														solistSarkiSirasi.set(indis, startIndex);
														List<Integer> siralarDiger = map.get(solistSonraki);
														yenidenSirala = true;
														for (int j = 0; j < siralarDiger.size(); j++) {
															if (siralarDiger.get(j) == startIndex) {
																siralarDiger.set(j, simdikiSira);
															}
														}
													}
												}
												if (yenidenSirala == false) {
													startIndex = oncekiSira - ((siraFark - fark));
													if (solistMap.containsKey(startIndex)) {
														String solistOnceki = solistMap.get(startIndex), solist = solistMap.get(oncekiSira);
														if (solistOnceki.equals(solist)) {
															int ilkIndis = solistSarkiSirasi.get(0) - (siraFark);
															if (solistMap.containsKey(ilkIndis)) {
																startIndex = ilkIndis;
																solistOnceki = solistMap.get(startIndex);
																oncekiSira = simdikiSira;
																yenidenSirala = true;
															}
														}
														if (!solistOnceki.equals(solist)) {
															guncellendi = true;
															Liste listeStart = listOrj.get(startIndex), listeOnceki = listOrj.get(oncekiSira);
															// System.out.println(listeStart.getId()
															// + " " +
															// listeOnceki.getId());
															listOrj.set(startIndex, listeOnceki);
															listOrj.set(oncekiSira, listeStart);
															solistMap.put(oncekiSira, solistOnceki);
															solistMap.put(startIndex, solist);
															solistSarkiSirasi.set(indis, startIndex);
															List<Integer> siralarDiger = map.get(solistOnceki);
															yenidenSirala = true;
															degisti = true;
															for (int j = 0; j < siralarDiger.size(); j++) {
																if (siralarDiger.get(j) == startIndex) {
																	siralarDiger.set(j, oncekiSira);

																}

															}
														}

													} else {
														farkVar = true;
													}

												}
												if (yenidenSirala) {
													degisti = true;
													for (int j = 0; j < solistSarkiSirasi.size() - 1; j++) {
														for (int k = j + 1; k < solistSarkiSirasi.size(); k++) {
															int deger1 = solistSarkiSirasi.get(j), deger2 = solistSarkiSirasi.get(k);
															if (deger1 > deger2) {
																solistSarkiSirasi.set(j, deger2);
																solistSarkiSirasi.set(k, deger1);
															}
														}
													}

												}
												oncekiYarimFark = (solistSarkiSirasi.get(i) - solistSarkiSirasi.get(i - 1)) / 2;
											} else
												oncekiYarimFark = (simdikiSira - oncekiSira) / 2;
											// if (islemAdet < fark * 2)
											oncekiYarimFark += (islemAdet % 2 == 0 ? 1 : 2);
										}
										if (guncellendi)
											System.out.println(islemAdet + ". " + key + " " + solistSarkiSirasi.toString() + " : " + siraFark);

									}
								}
								if (degisti == false)
									devam = false;
							} catch (Exception e2) {
								e2.printStackTrace();
								System.err.println("işlem Adet : " + islemAdet + " " + new Date() + "\n" + e2);
							}
							if (degisti == false || farkVar || islemAdet > 50) {
								sb = new StringBuffer();
								if (ilkSatir == null || ilkSatir.contains("EXTM3U") == false)
									sb.append("#EXTM3U\n");
								List<String> strList = new ArrayList<String>();
								if (duzgunBasladi)
									sb.append(ilkSatir + "\n");
								for (Liste listeSon : listOrj) {
									String str = (String) listeSon.getId();
									// System.out.println(listeSon.getNumValue()
									// + " -->" + str);
									if (!strList.contains(str)) {
										strList.add(str);
										if (str.trim().length() > 0) {
											sb.append(str + "\n");
											sb.append(listeSon.getValue() + "\n");
										}
									} else {
										sb.append(str + "\n");
									}

								}
								strList = null;
								if (sb.length() > 0) {
									String fileName = file.getAbsolutePath().replaceAll("m3u8", "m3u");
									File txt = new File(fileName);
									if (txt.exists())
										txt.delete();
									String content = sb.toString();
									try {
										// Util.fileWrite(content, fileName);
										BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileName, false), StandardCharsets.UTF_8));
										writer.write(content);
										writer.flush();
										writer.close();
									} catch (Exception e1) {
										e1.printStackTrace();
									}

									devam = !txt.exists();
									if (devam == false) {
										System.out.println(fileName + " oluştu.");
										JOptionPane.showMessageDialog(null, fileName);
									}
								}
								listOrj = null;
								sb = null;
							} else if (farkVar)
								devam = false;

						}

					}

					sb = null;
				}

				btn.setVisible(true);

			}
		});
	}

	/**
	 * @param searchTerm
	 * @param albumAdi
	 * @return
	 * @throws Exception
	 */
	private static String fetchCoverUrlFromItunes(String searchTerm, String albumAdi) throws Exception {
		String coverUrl = null;
		String apiUrl = "https://api.deezer.com/search?q=" + URLEncoder.encode(searchTerm, StandardCharsets.UTF_8.name());
		URL url = new URL(apiUrl);
		HttpURLConnection conn = (HttpURLConnection) url.openConnection();
		conn.setRequestMethod("GET");
		conn.setRequestProperty("User-Agent", "Mozilla/5.0");
		conn.setConnectTimeout(5000);
		conn.setReadTimeout(5000);

		StringBuilder response = new StringBuilder();
		try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
			String line;
			while ((line = in.readLine()) != null) {
				response.append(line);
			}
		}

		// JSON yanıtından artworkUrl100 alanını çek ve 600x600 yüksek
		// çözünürlüğe çevir
		LinkedHashMap<String, Object> map = gson.fromJson(response.toString(), LinkedHashMap.class);
		if (map != null && map.containsKey("data")) {
			List<LinkedTreeMap> list = (ArrayList<LinkedTreeMap>) map.get("data");
			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
				LinkedTreeMap linkedHashMap = (LinkedTreeMap) iterator.next();
				if (linkedHashMap.containsKey("album")) {
					LinkedTreeMap albumMap = (LinkedTreeMap) linkedHashMap.get("album");
					String title = albumMap.containsKey("title") ? (String) albumMap.get("title") : null;
					if (title != null && title.equals(albumAdi)) {
						if (albumMap.containsKey("cover_medium")) {
							coverUrl = (String) albumMap.get("cover_medium");
							break;
						} else if (albumMap.containsKey("cover_small")) {
							coverUrl = (String) albumMap.get("cover_small");
							break;
						} else if (albumMap.containsKey("cover_big")) {
							coverUrl = (String) albumMap.get("cover_big");
							break;
						}
					}

				}

			}

		}

		return coverUrl;
	}

	/**
	 * @param imageUrl
	 * @param savePath
	 * @throws Exception
	 */
	private static void downloadImage(String imageUrl, String savePath) throws Exception {
		URL url = new URL(imageUrl);
		URLConnection conn = url.openConnection();
		conn.setRequestProperty("User-Agent", "Mozilla/5.0");
		conn.setConnectTimeout(5000);
		conn.setReadTimeout(5000);

		try (InputStream in = conn.getInputStream()) {
			Files.copy(in, Paths.get(savePath), StandardCopyOption.REPLACE_EXISTING);
		}
	}

	/**
	 * @param text
	 * @return
	 */
	private static String fixEncoding(String text) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		// Metin ISO-8859-1 sınırları içindeyse ve bozuk UTF-8 bayt dizisi
		// içeriyorsa düzelt
		byte[] isoBytes = text.getBytes(StandardCharsets.ISO_8859_1);
		String reconstructed = new String(isoBytes, StandardCharsets.UTF_8);

		// Eğer ISO-8859-1 -> UTF-8 dönüşümü bozuk karakter () üretmediyse ve
		// orijinalden farklıysa düzeltilmiş halini döndür
		if (!reconstructed.contains("\uFFFD") && !reconstructed.equals(text)) {
			// text = reconstructed;
		}

		return text;
	}

	/**
	 * @param dosyaAdi
	 * @param sanatci
	 * @param sarkiAdi
	 * @return
	 */
	private static HashMap<FieldKey, String> getSongUrl(String dosyaAdi, String sanatci, String sarkiAdi) {
		HashMap<FieldKey, String> fieldGuncelleMap = null;
		String urlStr = "", encoding = "UTF-8", albumName = null;
		try {
			urlStr = lrclibAdres + "/api/get" + "?artist_name=" + java.net.URLEncoder.encode(sanatci.trim(), encoding) + "&track_name=" + java.net.URLEncoder.encode(sarkiAdi.trim(), encoding);
			java.net.URL url = new java.net.URL(urlStr);
			java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("User-Agent", "M3UListApp/1.0");
			conn.setRequestProperty("Accept", "application/json");
			conn.setConnectTimeout(15000);
			conn.setReadTimeout(20000);
			if (conn.getResponseCode() == 200) {
				java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
				StringBuilder response = new StringBuilder();
				String inputLine;
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
				LinkedHashMap<String, String> map = gson.fromJson(response.toString(), LinkedHashMap.class);
				if (map != null) {
					fieldGuncelleMap = new HashMap<FieldKey, String>();
					if (map.containsKey("albumName")) {
						albumName = fixEncoding(map.get("albumName"));
						if (albumName != null)
							fieldGuncelleMap.put(FieldKey.ALBUM, albumName.replaceAll("  ", " ").trim());
					}
					if (map.containsKey("syncedLyrics")) {
						contentLRC = map.get("syncedLyrics");
						if (contentLRC != null)
							contentLRC = contentLRC.replaceAll("  ", " ").trim();

					}
					if (map.containsKey("plainLyrics")) {
						String plainLyrics = map.get("plainLyrics");
						if (plainLyrics != null)
							fieldGuncelleMap.put(FieldKey.LYRICS, plainLyrics.replaceAll("  ", " ").trim());
						else
							System.out.println(dosyaAdi.trim() + " sözleri yok!");
					}

					map = null;
				}
			}
		} catch (Exception e) {
			System.err.println(urlStr + "\n" + (e.getMessage() != null ? e.getMessage() : "Hata oluştu!"));
		}

		return fieldGuncelleMap;

	}

	/**
	 * @param inputFilePath
	 * @param outputFilePath
	 *            setx /M PATH "%PATH%;C:\Program Files\Wondershare\UniConverter"
	 */
	private static void convertToMp3(String inputFilePath, String outputFilePath) {
		// FFmpeg komutunu argüman dizisi olarak hazırlıyoruz
		ProcessBuilder processBuilder = new ProcessBuilder("C:\\Program Files\\Wondershare\\UniConverter\\ffmpeg.exe", "-i", inputFilePath, "-codec:a", "libmp3lame", "-qscale:a", "2", outputFilePath);

		// Hata akışını standart çıktı ile birleştiriyoruz (Java 7 destekler)
		processBuilder.redirectErrorStream(true);

		try {
			// İşlemi başlat
			Process process = processBuilder.start();

			// Java 7'nin "try-with-resources" özelliği ile akışı güvenli bir
			// şekilde kapatıyoruz
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8"))) {
				String line = null;
				while ((line = reader.readLine()) != null) {
					System.out.println("FFmpeg : " + line);
				}
			}

			// İşlemin tamamlanmasını bekle ve çıkış kodunu al
			int exitCode = process.waitFor();
			if (exitCode == 0) {
				System.out.println("Başarılı! MP3 dosyası oluşturuldu: " + outputFilePath);
			} else {
				System.err.println("Dönüştürme başarısız oldu. Çıkış kodu: " + exitCode);
			}

		} catch (Exception e) {
			System.err.println("G/Ç Hatası. FFmpeg bilgisayarınızda kurulu ve PATH'e ekli mi? Detay: " + e.getMessage());
		}
	}

	/**
	 * @param klasor
	 * @param label
	 * @param sb
	 */
	private static void mp3KontrolEt(File klasor, StringBuffer sb) {
		File[] dosyalar = klasor != null ? klasor.listFiles() : null;
		if (dosyalar != null) {
			FieldKey[] alanlar = FieldKey.values();
			HashMap<Object, String> fieldGuncelleMap = new HashMap<Object, String>();

			for (int i = 0; i < dosyalar.length; i++) {
				File mp3File = dosyalar[i];
				contentLRC = null;
				if (mp3File.isDirectory()) {
					mp3KontrolEt(mp3File, sb);
				} else if (mp3File.isFile() && mp3File.getName().toLowerCase().endsWith(".mp3")) {
					String line = mp3File.getAbsolutePath();
					String oldStr = line;
					if (line.indexOf(" .") > 0 || line.indexOf("  ") > 0 || (line.indexOf("-") > 0 && line.indexOf("-") == line.lastIndexOf("-"))) {
						if (line.indexOf("-") > 0 && line.indexOf("-") == line.lastIndexOf("-"))
							line = line.replaceAll("-", " - ");
						while (line.indexOf("  ") > 0)
							line = line.replaceAll("  ", " ");
						if (line.indexOf(" .") > 0)
							line = Util.replaceAllManuel(line, " .", ".");
						if (line.equals(oldStr) == false) {
							System.err.println(mp3File.getAbsolutePath() + " boşluk " + line + " düzenlendi!");
							mp3File.renameTo(new File(line));
							mp3File = new File(line);
							oldStr = line;
						}
					}
					resimDosya = null;
					boolean dosyaVar = false;
					String dosyaAdi = "";
					String mp3Adi = mp3File.getName();
					mp3Adi = mp3Adi.substring(0, mp3Adi.lastIndexOf("."));
					AudioFile audioFile = null;
					String sarkiAdi = "";
					String sanatci = "";
					String albumAdi = "";
					String[] dizi = mp3Adi.split("-");
					try {
						fieldGuncelleMap.clear();
						audioFile = AudioFileIO.read(mp3File);
					} catch (Exception e) {
						audioFile = null;
					}
					ID3v2 id3v2Tag = null;
					Mp3File mp3file = null;
					try {
						mp3file = new Mp3File(mp3File.getAbsolutePath(), 8192, false);
						if (mp3file.hasId3v2Tag())
							id3v2Tag = mp3file.getId3v2Tag();
					} catch (Exception e) {
						// TODO: handle exception
					}
					try {
						if (audioFile == null) {
							String newStr = oldStr.substring(0, oldStr.lastIndexOf(".")) + "_new.mp3";
							convertToMp3(oldStr, newStr);
							File yeniDosya = new File(newStr);
							if (yeniDosya.exists()) {
								if (mp3File.delete()) {
									if (yeniDosya.renameTo(mp3File)) {
										audioFile = AudioFileIO.read(mp3File);
									}

								}
							}
						}
					} catch (Exception e) {
					}

					try {
						Tag tag = audioFile != null ? audioFile.getTag() : null;
						if (tag != null) {
							List<Artwork> list = tag.getArtworkList();
							if (list != null && list.isEmpty())
								list = null;
							sarkiAdi = fixEncoding(tag.getFirst(FieldKey.TITLE));
							sanatci = fixEncoding(tag.getFirst(FieldKey.ARTIST));
							albumAdi = fixEncoding(tag.getFirst(FieldKey.ALBUM));

							for (FieldKey alan : alanlar) {
								String deger = null;
								if (alan.equals(FieldKey.COVER_ART))
									continue;
								try {
									deger = tag.getFirst(alan);
								} catch (Exception e) {
									deger = "";
								}

								if (deger != null) {
									if (deger.trim().length() > 0) {
										if (alan.equals(FieldKey.REMIXER) || alan.equals(FieldKey.CONDUCTOR)) {
											fieldGuncelleMap.put(alan, "");
										} else if (alan.equals(FieldKey.LYRICS) == false && alan.equals(FieldKey.LYRICIST) == false && alan.equals(FieldKey.TITLE) == false && alan.equals(FieldKey.ARTIST) == false && alan.equals(FieldKey.ALBUM_ARTIST) == false && alan.equals(FieldKey.ALBUM) == false) {
											fieldGuncelleMap.put(alan, "");
										}
									}
								}
							}
							dosyaAdi = sanatci.trim() + " - " + sarkiAdi.trim();
							if (sanatci.equals("") || sarkiAdi.equals("")) {

								if (dizi.length == 2 && mp3Adi.indexOf("-") == mp3Adi.lastIndexOf("-")) {
									try {
										if (sanatci.equals("")) {
											sanatci = dizi[0].trim();
											if (sanatci.equals("") == false)
												fieldGuncelleMap.put(FieldKey.ALBUM_ARTIST, sanatci);

										}
										if (sarkiAdi.equals("")) {
											sarkiAdi = dizi[1].trim();
											if (sarkiAdi.equals("") == false)
												fieldGuncelleMap.put(FieldKey.TITLE, sarkiAdi);
										}

									} catch (Exception e2) {

									}
								}
							}
							if (sanatci.equals("") == false) {
								String albumSanatci = tag.getFirst(FieldKey.ARTIST);
								if (albumSanatci.trim().equals(""))
									fieldGuncelleMap.put(FieldKey.ARTIST, sanatci);
							}
							if (sarkiAdi.equals("") == false) {
								String album = tag.getFirst(FieldKey.ALBUM);
								if (album.trim().equals(""))
									fieldGuncelleMap.put(FieldKey.ALBUM, sarkiAdi);
							}
							if (sozAdresiAcik == null || sozAdresiAcik) {
								if (sanatci.equals("") == false && sarkiAdi.equals("") == false) {
									String lyrics = tag.getFirst(FieldKey.LYRICS);
									if (lyrics == null || lyrics.trim().length() == 0) {
										HashMap<FieldKey, String> sarkiMap = getSongUrl(oldStr, sanatci, sarkiAdi);
										if (sarkiMap != null) {
											if (sarkiMap.containsKey(FieldKey.LYRICS))
												lyrics = sarkiMap.get(FieldKey.LYRICS);
											if (lyrics != null && lyrics.length() > 0) {
												fieldGuncelleMap.put(FieldKey.LYRICS, lyrics);
												if (sarkiMap.containsKey(FieldKey.ALBUM)) {
													String sarkiAlbum = sarkiMap.get(FieldKey.ALBUM);
													if (sarkiAlbum.trim().equalsIgnoreCase(albumAdi) == false) {
														fieldGuncelleMap.put(FieldKey.ALBUM, sarkiAlbum.trim());
														albumAdi = sarkiAlbum.trim();
													}

												}
											}
											sarkiMap = null;
										}
									}
									resimDosyaAdi = albumAdi != null && albumAdi.trim().length() > 0 ? oldStr.substring(0, oldStr.indexOf("-")) + "- " + albumAdi + ".jpg" : null;
									resimDosya = resimDosyaAdi != null ? new File(resimDosyaAdi) : null;
									dosyaVar = resimDosya != null && resimDosya.exists();

									if (dosyaVar == false && albumAdi != null) {
										resimDosya = null;
										String searchQuery = (sanatci + " " + sarkiAdi).trim();
										try {
											String coverUrl = fetchCoverUrlFromItunes(searchQuery, albumAdi);
											if (coverUrl != null)
												downloadImage(coverUrl, resimDosyaAdi);
											resimDosya = new File(resimDosyaAdi);
										} catch (Exception e1) {
										}
									}
								}
							}
							if (resimDosya != null) {
								if (resimDosya.exists() == false)
									resimDosya = null;
								else if (list == null && (id3v2Tag == null || id3v2Tag.getAlbumImage() == null)) {
									list = new ArrayList<Artwork>();
									Artwork artwork = Artwork.createArtworkFromFile(resimDosya);
									artwork.setDescription(resimDosya.getName()); // Dosya
																					// adını
																					// açıklama
																					// alanına
																					// kaydeder
									tag.deleteArtworkField();
									tag.setField(artwork);
									audioFile.commit();
									list.add(artwork);
									dosyaVar = false;
								}
							}

							if (fieldGuncelleMap.isEmpty() == false || ((list != null || resimDosya != null) && dosyaVar == false)) {
								String str = oldStr + " --> ", enter = "";

								if (contentLRC != null) {
									String fileName = oldStr.substring(0, oldStr.lastIndexOf(".")) + ".lrc";
									File sozDosyasi = new File(fileName);
									if (sozDosyasi.exists())
										sozDosyasi.delete();
									fieldGuncelleMap.put(FieldKey.LYRICS, contentLRC);
									Util.fileWrite(contentLRC, fileName);
									// enter = "\n";
									// str += enter + sozDosyasi.getName() +
									// " şarkı sözü dosyası oluşturuldu.";
								}
								if (resimDosya != null && dosyaVar == false) {
									str += enter + resimDosya.getName() + " resimi yazıldı.";
									enter = "\n";
								}
								for (Iterator iterator = fieldGuncelleMap.keySet().iterator(); iterator.hasNext();) {
									FieldKey fieldKey = (FieldKey) iterator.next();
									String deger = fieldGuncelleMap.get(fieldKey);
									if (fieldKey.equals(FieldKey.COMMENT) || fieldKey.equals(FieldKey.COVER_ART))
										tag.deleteField(fieldKey);
									else {
										if (deger.length() > 0) {
											if (tag.hasField(fieldKey.name()) == false)
												tag.createField(fieldKey, "");
										}
										try {
											tag.setField(fieldKey, deger);

										} catch (Exception e) {
											System.err.println(fieldKey + " " + deger);
										}

									}
									if (fieldKey.equals(FieldKey.LYRICS) == false) {
										enter = "\n";
										str += enter + fieldKey.name() + " = '" + deger + "'";
									} else
										str += enter + "Şarkı sözü" + (contentLRC != null ? " dosyası" : "") + " yazıldı.";
								}
								if (resimDosya == null && list != null)
									tag.deleteArtworkField();
								audioFile.commit();
								System.out.println(str);
								if (sanatci.equals("") == false && sarkiAdi.equals("") == false)
									dosyaAdi = sanatci.trim() + " - " + sarkiAdi.trim();

							}

						}

					} catch (Exception e2) {
						sb.append(e2 + "\n");
					}

					if (audioFile == null) {
						try {

							if (id3v2Tag != null) {
								String lyrics = id3v2Tag.getLyrics() != null ? id3v2Tag.getLyrics().trim() : "";
								sanatci = id3v2Tag.getArtist() != null ? id3v2Tag.getArtist().trim() : "";
								sarkiAdi = id3v2Tag.getTitle() != null ? id3v2Tag.getTitle().trim() : "";
								albumAdi = id3v2Tag.getAlbum() != null ? id3v2Tag.getAlbum().trim() : "";
								if (id3v2Tag.getAlbumImage() != null)
									fieldGuncelleMap.put(FieldKey.COVER_ART, id3v2Tag.getAlbumImageMimeType());
								if (sanatci.equals("") || sarkiAdi.equals("")) {
									if (dizi.length == 2 && mp3Adi.indexOf("-") == mp3Adi.lastIndexOf("-")) {
										try {
											if (sanatci.equals("")) {
												sanatci = dizi[0].trim();
												if (sanatci.equals("") == false)
													fieldGuncelleMap.put(FieldKey.ALBUM_ARTIST, sanatci);

											}
											if (sarkiAdi.equals("")) {
												sarkiAdi = dizi[1].trim();
												if (sarkiAdi.equals("") == false)
													fieldGuncelleMap.put(FieldKey.TITLE, sarkiAdi);
											}

										} catch (Exception e2) {

										}
									}
								}
								if (sanatci.equals("") == false) {
									String albumSanatci = id3v2Tag.getAlbumArtist() != null ? id3v2Tag.getAlbumArtist().trim() : "";
									if (albumSanatci.trim().equals(""))
										fieldGuncelleMap.put(FieldKey.ARTIST, sanatci);
								}
								if (sarkiAdi.equals("") == false) {
									String album = id3v2Tag.getAlbum() != null ? id3v2Tag.getAlbum().trim() : "";
									if (album.trim().equals("")) {
										fieldGuncelleMap.put(FieldKey.ALBUM, sarkiAdi);
										albumAdi = sarkiAdi;
									} else
										albumAdi = album;

								}
								if (lyrics == null || lyrics.trim().length() == 0) {
									HashMap<FieldKey, String> sarkiMap = getSongUrl(oldStr, sanatci, sarkiAdi);
									if (sarkiMap != null) {
										if (sarkiMap.containsKey(FieldKey.LYRICS))
											lyrics = sarkiMap.get(FieldKey.LYRICS);
										if (lyrics != null && lyrics.length() > 0) {
											fieldGuncelleMap.put(FieldKey.LYRICS, lyrics);
											if (sarkiMap.containsKey(FieldKey.ALBUM)) {
												String sarkiAlbum = sarkiMap.get(FieldKey.ALBUM);
												if (sarkiAlbum.trim().equalsIgnoreCase(albumAdi) == false) {
													albumAdi = sarkiAlbum.trim();
													fieldGuncelleMap.put(FieldKey.ALBUM, sarkiAlbum.trim());
												}
											}
										}
										sarkiMap = null;
									}
								}
								resimDosyaAdi = albumAdi != null && albumAdi.trim().length() > 0 ? oldStr.substring(0, oldStr.indexOf("-")) + "- " + albumAdi + ".jpg" : null;
								resimDosya = resimDosyaAdi != null ? new File(resimDosyaAdi) : null;
								dosyaVar = resimDosya != null && resimDosya.exists();
								if (dosyaVar == false && albumAdi != null) {
									resimDosya = null;
									String searchQuery = (sanatci + " " + sarkiAdi).trim();
									try {
										String coverUrl = fetchCoverUrlFromItunes(searchQuery, albumAdi);
										if (coverUrl != null)
											downloadImage(coverUrl, resimDosyaAdi);
										resimDosya = new File(resimDosyaAdi);
									} catch (Exception e1) {
									}
								}
								if (resimDosya != null && resimDosya.exists() == false)
									resimDosya = null;
								if (fieldGuncelleMap.isEmpty() == false || (resimDosya != null && dosyaVar == false)) {
									String str = oldStr + " --> ", enter = "";
									if (resimDosya != null && dosyaVar == false) {
										enter = "\n";
										str += enter + resimDosya.getName() + " resimi yazıldı.";
									}
									for (Iterator iterator = fieldGuncelleMap.keySet().iterator(); iterator.hasNext();) {
										FieldKey fieldKey = (FieldKey) iterator.next();
										String deger = fieldGuncelleMap.get(fieldKey);
										if (fieldKey.equals(FieldKey.COVER_ART))
											id3v2Tag.clearAlbumImage();
										else {
											if (fieldKey.equals(FieldKey.ALBUM))
												id3v2Tag.setAlbum(deger);
											else if (fieldKey.equals(FieldKey.TITLE))
												id3v2Tag.setTitle(deger);
											else if (fieldKey.equals(FieldKey.ARTIST))
												id3v2Tag.setArtist(deger);
											else if (fieldKey.equals(FieldKey.ALBUM_ARTIST))
												id3v2Tag.setAlbumArtist(deger);
											else if (fieldKey.equals(FieldKey.LYRICS))
												id3v2Tag.setLyrics(deger);
										}

										if (fieldKey.equals(FieldKey.LYRICS) == false) {
											enter = "\n";
											str += enter + fieldKey.name() + " = '" + deger + "'";
										} else
											str += enter + "Şarkı sözü yazıldı.";
									}
									String tempPath = mp3File.getAbsolutePath() + ".tmp";
									mp3file.save(tempPath);
									File tempFile = new File(tempPath);
									if (mp3File.delete()) {
										if (tempFile.renameTo(mp3File)) {
											System.out.println(str);
										} else {
											System.err.println("Hata: Geçici dosya adı orijinal dosya adıyla değiştirilemedi.");
										}
									}

								}
								if (sanatci.equals("") == false && sarkiAdi.equals("") == false)
									dosyaAdi = sanatci.trim() + " - " + sarkiAdi.trim();

							}
						} catch (Exception e) {
							sb.append(e.getMessage() + " --> " + oldStr + "\n");
						}
					}
					if (audioFile != null || mp3file != null) {
						if (dosyaAdi.equals(mp3Adi) == false) {
							String str = oldStr + " --> " + dosyaAdi;
							sb.append(str + "\n");
						}
					}
				}
			}
		}
	}
}
